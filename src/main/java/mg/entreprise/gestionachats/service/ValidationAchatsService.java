package mg.entreprise.gestionachats.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mg.entreprise.gestionachats.service.demande.DemandeWorkflowService;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ValidationAchatsService {
    private final JdbcTemplate jdbc;
    private final DemandeWorkflowService workflow;

    public ValidationAchatsService(JdbcTemplate jdbc, DemandeWorkflowService workflow) {
        this.jdbc = jdbc;
        this.workflow = workflow;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> demandesAValider(String role) {
        return jdbc.queryForList("""
            select d.id as id_demande, vm.id as validation_id, d.code as code_demande, u.code as demandeur, u.nom as nom_demandeur,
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
    public Map<String, Object> demandePourValidation(Long demandeId, String role) {
        String code = jdbc.queryForObject("""
            select d.code
              from achats.validations_montant vm
              join achats.demandes_achat d on d.id=vm.demande_id
              join achats.roles r on r.id=vm.role_validateur_id
              join achats.statuts_demande s on s.id=vm.statut_id
             where d.id=? and r.code=? and s.code='EN_ATTENTE'
             order by vm.numero_tentative desc limit 1
            """, String.class, demandeId, role);
        return demande(code);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> demandePourRole(String code, String role) {
        Long count = jdbc.queryForObject("""
            select count(*)
              from achats.validations_montant vm
              join achats.demandes_achat d on d.id=vm.demande_id
              join achats.roles r on r.id=vm.role_validateur_id
              join achats.statuts_demande s on s.id=vm.statut_id
             where d.code=? and r.code=? and s.code='EN_ATTENTE'
            """, Long.class, code, role);
        if (count == null || count == 0) throw new IllegalArgumentException("Demande absente de votre file de validation.");
        return demande(code);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> lignesDemande(String code) {
        return jdbc.queryForList("""
            select v.*, b.code as budget_centre_code, b.libelle as budget_centre,
                   b.departement as budget_departement, b.exercice as budget_exercice,
                   b.budget_alloue, b.budget_consomme, b.budget_restant,
                   af.montant_a_affecter as montant_affecte,
                   af.budget_avant as budget_avant_affectation,
                   af.budget_a_relever
              from achats.v_lignes_demande_achat v
              join achats.demandes_achat_lignes l on l.id=v.id
              left join achats.v_budget_centres_cout b on b.id=l.centre_cout_id
              left join lateral (
                  select a.montant_a_affecter, a.budget_avant, a.budget_a_relever
                    from achats.affectations_centre_cout a
                   where a.demande_ligne_id=l.id and a.centre_cout_id=l.centre_cout_id
                   order by a.affecte_le desc, a.id desc limit 1
              ) af on true
             where v.id_demande=?
             order by v.numero_ligne
            """, code);
    }

    public record Tarif(BigDecimal prix, BigDecimal tva) {}
    public record ProduitCompare(String article, String designation, BigDecimal quantite, List<Tarif> tarifs) {}

    @Transactional(readOnly = true)
    public List<ProduitCompare> comparaison(String code, List<Map<String, Object>> offres) {
        var prixParLigne = new java.util.HashMap<Long, Map<Long, Tarif>>();
        for (var tarif : jdbc.queryForList("""
                select l.demande_ligne_id, l.offre_id, l.prix_unitaire_ht, l.taux_tva
                from achats.offres_fournisseur_lignes l
                join achats.offres_fournisseur o on o.id=l.offre_id
                join achats.demandes_achat d on d.id=o.demande_id
                where d.code=?
                """, code)) {
            prixParLigne.computeIfAbsent((Long) tarif.get("demande_ligne_id"), id -> new java.util.HashMap<>())
                    .put((Long) tarif.get("offre_id"), new Tarif(
                            (BigDecimal) tarif.get("prix_unitaire_ht"), (BigDecimal) tarif.get("taux_tva")));
        }
        return lignesDemande(code).stream().map(ligne -> {
            var tarifs = prixParLigne.getOrDefault((Long) ligne.get("id"), Map.of());
            return new ProduitCompare((String) ligne.get("article"), (String) ligne.get("designation"),
                    (BigDecimal) ligne.get("quantite"), offres.stream()
                            .map(offre -> tarifs.get((Long) offre.get("offre_id"))).toList());
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> offres(String code) {
        return jdbc.queryForList("select * from achats.v_offres_fournisseur_totaux where id_demande=? order by total_ttc, fournisseur", code);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> demandesAvecOffres(String role) {
        if (!List.of("FINANCE", "COMPTABLE").contains(role))
            throw new org.springframework.security.access.AccessDeniedException("Rôle de validation inconnu.");
        return jdbc.queryForList("""
            select distinct d.code as code_demande,u.nom as nom_demandeur
              from achats.demandes_achat d
              join achats.utilisateurs u on u.id=d.demandeur_id
              join achats.offres_fournisseur o on o.demande_id=d.id
             where exists (
                   select 1 from achats.validations_montant vm
                   join achats.statuts_demande s on s.id=vm.statut_id
                   join achats.roles r on r.id=vm.role_validateur_id
                    where vm.demande_id=d.id and s.code='VALIDE' and r.code=?
                      and vm.numero_tentative=(select max(vm2.numero_tentative) from achats.validations_montant vm2 where vm2.demande_id=d.id)
             ) and not exists (
                   select 1 from achats.choix_offres c
                   left join achats.decisions_direction dd on dd.choix_offre_id=c.id
                    where c.demande_id=d.id and c.actif=true
                      and (dd.id is null or dd.decision='ACCEPTER')
             )
             order by d.code desc
            """, role);
    }

    private void verifierCircuitChoixOffre(Long demandeId, String role) {
        if (!List.of("FINANCE", "COMPTABLE").contains(role))
            throw new org.springframework.security.access.AccessDeniedException("Rôle de validation inconnu.");
        Long valide = jdbc.queryForObject("""
            select count(*) from achats.validations_montant vm
            join achats.statuts_demande s on s.id=vm.statut_id
            join achats.roles r on r.id=vm.role_validateur_id
            where vm.demande_id=? and vm.numero_tentative=(
                select max(vm2.numero_tentative) from achats.validations_montant vm2 where vm2.demande_id=vm.demande_id
            ) and s.code='VALIDE' and r.code=?
            """, Long.class, demandeId, role);
        if (valide == null || valide != 1)
            throw new BusinessRuleException("Seul le rôle du circuit ayant validé le montant peut transmettre le choix d’offre.");
        Long choixBloquant = jdbc.queryForObject("""
            select count(*) from achats.choix_offres c
            left join achats.decisions_direction dd on dd.choix_offre_id=c.id
            where c.demande_id=? and c.actif=true and (dd.id is null or dd.decision='ACCEPTER')
            """, Long.class, demandeId);
        if (choixBloquant != null && choixBloquant > 0)
            throw new BusinessRuleException("Un choix d’offre est déjà transmis ou approuvé pour cette demande.");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> choixOffreActif(String codeDemande) {
        List<Map<String,Object>> choix = jdbc.queryForList("""
            select fo.nom as fournisseur, co.montant_ttc, co.commentaire, co.date_choix,
                   u.nom as choisi_par, r.libelle as role_choix
              from achats.choix_offres co
              join achats.demandes_achat d on d.id=co.demande_id
              join achats.offres_fournisseur o on o.id=co.offre_id
              join achats.fournisseurs fo on fo.id=o.fournisseur_id
              join achats.utilisateurs u on u.id=co.choisi_par_id
              join achats.roles r on r.id=u.role_id
             where d.code=? and co.actif=true
            """, codeDemande);
        return choix.isEmpty() ? null : choix.get(0);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> lignesOffre(Long offreId) {
        return jdbc.queryForList("select * from achats.v_offres_fournisseur where offre_id=? order by article_code", offreId);
    }

    @Transactional
    public void deciderMontant(String code, String role, String login, boolean accepte, String commentaire) {
        if (!accepte && (commentaire == null || commentaire.isBlank()))
            throw new BusinessRuleException("Un motif est obligatoire pour refuser la demande.");
        Long demandeId = jdbc.queryForObject("select id from achats.demandes_achat where code=? for update", Long.class, code);
        Long validationId = jdbc.queryForObject("""
            select vm.id from achats.validations_montant vm
            join achats.demandes_achat d on d.id=vm.demande_id
            join achats.roles r on r.id=vm.role_validateur_id
            join achats.statuts_demande s on s.id=vm.statut_id
            where d.code=? and r.code=? and s.code='EN_ATTENTE'
            order by vm.numero_tentative desc limit 1
            """, Long.class, code, role);
        Long userId = utilisateurRole(login, role);
        String statut = accepte ? "VALIDE" : "REFUSE";
        jdbc.update("update achats.validations_montant set statut_id=(select id from achats.statuts_demande where code=?), valide_par_id=?, date_decision=current_timestamp, commentaire=? where id=?",
                statut, userId, safe(commentaire), validationId);
        workflow.enregistrer(demandeId, "MONTANT_" + statut + "_" + role + "_" + validationId,
                "VALIDATION_MONTANT", statut, userId, safe(commentaire));
    }

    @Transactional
    public void choisirOffre(String codeDemande, Long offreId, String role, String login, String commentaire) {
        Long demandeId = jdbc.queryForObject("select id from achats.demandes_achat where code=? for update", Long.class, codeDemande);
        verifierCircuitChoixOffre(demandeId, role);
        Long matching = jdbc.queryForObject("select count(*) from achats.offres_fournisseur where id=? and demande_id=?", Long.class, offreId, demandeId);
        if (matching == null || matching == 0) throw new IllegalArgumentException("Cette offre ne correspond pas à la demande.");
        jdbc.update("update achats.choix_offres set actif=false where demande_id=? and actif=true", demandeId);
        Long userId = utilisateurRole(login, role);
        BigDecimal total = jdbc.queryForObject("select total_ttc from achats.v_offres_fournisseur_totaux where offre_id=?", BigDecimal.class, offreId);
        Long centre = jdbc.query("select centre_cout_id from achats.demandes_achat where id=?", rs -> rs.next() ? (Long) rs.getObject(1) : null, demandeId);
        jdbc.update("""
            insert into achats.choix_offres(demande_id,offre_id,choisi_par_id,montant_ttc,centre_cout_id,commentaire,actif)
            values(?,?,?,?,?,?,true)
            """, demandeId, offreId, userId, total, centre, safe(commentaire));
    }

    private Long utilisateurRole(String login, String role) {
        return jdbc.queryForObject("""
            select u.id from achats.utilisateurs u
            join achats.roles r on r.id=u.role_id
            where u.nom_utilisateur=? and r.code=? and u.actif=true
            """, Long.class, login, role);
    }
    private String safe(String value) { return value == null ? "" : value.trim(); }
}
