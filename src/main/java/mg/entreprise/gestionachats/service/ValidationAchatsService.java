package mg.entreprise.gestionachats.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ValidationAchatsService {
    private final JdbcTemplate jdbc;

    public ValidationAchatsService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> demandesAValider(String role) {
        return jdbc.queryForList("""
            select vm.id, d.code as code_demande, u.code as demandeur, u.nom as nom_demandeur,
                   dep.code as code_departement, dep.nom as departement, d.date_souhaitee,
                   d.date_demande, s.libelle as statut, vm.montant_min, vm.montant_max
              from achats.validations_montant vm
              join achats.demandes_achat d on d.id=vm.demande_id
              join achats.utilisateurs u on u.id=d.demandeur_id
              join achats.departements dep on dep.id=d.departement_id
              join achats.statuts_demande s on s.id=vm.statut_id
              join achats.roles r on r.id=vm.role_validateur_id
             where r.code=? and s.code='EN_ATTENTE'
             order by vm.assigne_le, d.code
            """, role);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> demande(String code) {
        return jdbc.queryForMap("""
            select d.id, d.code, u.code as demandeur_code, u.nom as demandeur,
                   dep.code as departement_code, dep.nom as departement,
                   d.justification, d.date_souhaitee, d.date_demande,
                   coalesce(sum(l.quantite*l.pu_min_estime),0) as total_min,
                   coalesce(sum(l.quantite*l.pu_max_estime),0) as total_max
              from achats.demandes_achat d
              join achats.utilisateurs u on u.id=d.demandeur_id
              join achats.departements dep on dep.id=d.departement_id
              left join achats.demandes_achat_lignes l on l.demande_id=d.id
             where d.code=?
             group by d.id,u.code,u.nom,dep.code,dep.nom
            """, code);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> lignesDemande(String code) {
        return jdbc.queryForList("select * from achats.v_lignes_demande_achat where id_demande=? order by numero_ligne", code);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> offres(String code) {
        return jdbc.queryForList("select * from achats.v_offres_fournisseur_totaux where id_demande=? order by total_ttc, fournisseur", code);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> demandesAvecOffres() {
        return jdbc.queryForList("select distinct d.code as code_demande,u.nom as nom_demandeur from achats.demandes_achat d join achats.utilisateurs u on u.id=d.demandeur_id join achats.offres_fournisseur o on o.demande_id=d.id order by d.code desc");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> lignesOffre(Long offreId) {
        return jdbc.queryForList("select * from achats.v_offres_fournisseur where offre_id=? order by article_code", offreId);
    }

    @Transactional
    public void deciderMontant(String code, String role, boolean accepte, String commentaire) {
        Long validationId = jdbc.queryForObject("""
            select vm.id from achats.validations_montant vm
            join achats.demandes_achat d on d.id=vm.demande_id
            join achats.roles r on r.id=vm.role_validateur_id
            join achats.statuts_demande s on s.id=vm.statut_id
            where d.code=? and r.code=? and s.code='EN_ATTENTE'
            order by vm.numero_tentative desc limit 1
            """, Long.class, code, role);
        Long userId = utilisateurRole(role);
        String statut = accepte ? "VALIDE" : "REFUSE";
        jdbc.update("update achats.validations_montant set statut_id=(select id from achats.statuts_demande where code=?), valide_par_id=?, date_decision=current_timestamp, commentaire=? where id=?",
                statut, userId, safe(commentaire), validationId);
        Long demandeId = jdbc.queryForObject("select id from achats.demandes_achat where code=?", Long.class, code);
        Long etatId = jdbc.queryForObject("select id from achats.etats_achat where code='VALIDATION_MONTANT'", Long.class);
        Long statutId = jdbc.queryForObject("select id from achats.statuts_demande where code=?", Long.class, statut);
        Long roleId = jdbc.queryForObject("select id from achats.roles where code=?", Long.class, role);
        jdbc.update("""
            insert into achats.historique_demandes(demande_id,evenement_code,etat_id,statut_id,utilisateur_id,role_id,commentaire)
            values(?,?,?,?,?,?,?) on conflict(demande_id,evenement_code) do nothing
            """, demandeId, "MONTANT_" + statut + "_" + role + "_" + validationId, etatId, statutId, userId, roleId, safe(commentaire));
    }

    @Transactional
    public void choisirOffre(String codeDemande, Long offreId, String role, String commentaire) {
        Long demandeId = jdbc.queryForObject("select id from achats.demandes_achat where code=?", Long.class, codeDemande);
        Long montantValide = jdbc.queryForObject("select count(*) from achats.validations_montant vm join achats.statuts_demande s on s.id=vm.statut_id where vm.demande_id=? and s.code='VALIDE'", Long.class, demandeId);
        if (montantValide == null || montantValide == 0) throw new IllegalArgumentException("Le montant de la demande doit être validé avant le choix d’une offre.");
        Long matching = jdbc.queryForObject("select count(*) from achats.offres_fournisseur where id=? and demande_id=?", Long.class, offreId, demandeId);
        if (matching == null || matching == 0) throw new IllegalArgumentException("Cette offre ne correspond pas à la demande.");
        jdbc.update("update achats.choix_offres set actif=false where demande_id=? and actif=true", demandeId);
        Long userId = utilisateurRole(role);
        BigDecimal total = jdbc.queryForObject("select total_ttc from achats.v_offres_fournisseur_totaux where offre_id=?", BigDecimal.class, offreId);
        Long centre = jdbc.query("select centre_cout_id from achats.demandes_achat where id=?", rs -> rs.next() ? (Long) rs.getObject(1) : null, demandeId);
        jdbc.update("""
            insert into achats.choix_offres(demande_id,offre_id,choisi_par_id,montant_ttc,centre_cout_id,commentaire,actif)
            values(?,?,?,?,?,?,true)
            """, demandeId, offreId, userId, total, centre, safe(commentaire));
    }

    private Long utilisateurRole(String role) {
        String code = role.equals("FINANCE") ? "USR-FIN-001" : "USR-CPT-001";
        return jdbc.queryForObject("select id from achats.utilisateurs where code=?", Long.class, code);
    }
    private String safe(String value) { return value == null ? "" : value.trim(); }
}
