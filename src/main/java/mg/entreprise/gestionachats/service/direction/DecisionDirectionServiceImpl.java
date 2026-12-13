package mg.entreprise.gestionachats.service.direction;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import mg.entreprise.gestionachats.dto.direction.DecisionDirectionForm;
import mg.entreprise.gestionachats.repository.referentiel.UtilisateurRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import mg.entreprise.gestionachats.service.demande.DemandeWorkflowService;
import org.springframework.transaction.annotation.Transactional;

/** Lecture des projections Direction et écriture exclusivement dans decisions_direction. */
@Service
public class DecisionDirectionServiceImpl implements DecisionDirectionService, mg.entreprise.gestionachats.service.integration.OffreApprouveePort {
    private final DemandeWorkflowService workflow;
    private final JdbcTemplate jdbc;
    private final UtilisateurRepository utilisateurs;
    public DecisionDirectionServiceImpl(JdbcTemplate jdbc, UtilisateurRepository utilisateurs, DemandeWorkflowService workflow) { this.workflow=workflow; this.jdbc=jdbc;this.utilisateurs=utilisateurs; }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> offresEnAttente() {
        return jdbc.queryForList("""
            SELECT c.id AS choix_offre_id,d.id AS demande_id,d.code AS id_demande,d.justification,
              d.date_souhaitee,d.date_demande,u.nom AS demandeur,dep.nom AS departement,
              o.id AS offre_id,o.code AS id_offre,f.nom AS fournisseur,c.montant_ttc,
              c.date_choix,c.commentaire AS commentaire_choix,o.delai_livraison_jours,
              o.delai_paiement_jours,o.condition_vente,validation.role_attendu
            FROM achats.choix_offres c JOIN achats.demandes_achat d ON d.id=c.demande_id
            JOIN achats.utilisateurs u ON u.id=d.demandeur_id JOIN achats.departements dep ON dep.id=d.departement_id
            JOIN achats.offres_fournisseur o ON o.id=c.offre_id JOIN achats.fournisseurs f ON f.id=o.fournisseur_id
            JOIN achats.utilisateurs choix_par ON choix_par.id=c.choisi_par_id
            JOIN achats.roles role_choix ON role_choix.id=choix_par.role_id
            JOIN LATERAL (
                SELECT r.code AS role_attendu,s.code AS statut
                  FROM achats.validations_montant vm
                  JOIN achats.roles r ON r.id=vm.role_validateur_id
                  JOIN achats.statuts_demande s ON s.id=vm.statut_id
                 WHERE vm.demande_id=d.id
                 ORDER BY vm.numero_tentative DESC LIMIT 1
            ) validation ON validation.statut='VALIDE' AND validation.role_attendu=role_choix.code
            LEFT JOIN achats.decisions_direction dd ON dd.choix_offre_id=c.id
            WHERE c.actif=true AND dd.id IS NULL ORDER BY c.date_choix,c.id
            """);
    }
    @Override @Transactional(readOnly=true)
    public java.util.Optional<mg.entreprise.gestionachats.service.integration.OffreApprouveePort.Approbation> consulter(Long demandeId){
        var rows=jdbc.query("""
          SELECT c.id,c.offre_id FROM achats.choix_offres c JOIN achats.decisions_direction d ON d.choix_offre_id=c.id
          WHERE c.demande_id=? AND c.actif=true AND d.decision='ACCEPTER'
          """,(rs,n)->new mg.entreprise.gestionachats.service.integration.OffreApprouveePort.Approbation(rs.getLong("id"),rs.getLong("offre_id")),demandeId);
        return rows.stream().findFirst();
    }
    @Transactional(readOnly=true)
    public Map<String,Object> detailOffre(Long choixId) {
        var res=jdbc.queryForList("""
            SELECT c.id AS choix_offre_id,d.id AS demande_id,d.code AS id_demande,d.justification,
              d.date_souhaitee,d.date_demande,u.nom AS demandeur,dep.nom AS departement,
              o.id AS offre_id,o.code AS id_offre,f.nom AS fournisseur,c.montant_ttc,
              c.date_choix,c.commentaire AS commentaire_choix,o.delai_livraison_jours,
              o.delai_paiement_jours,o.condition_vente,validation.role_attendu
            FROM achats.choix_offres c JOIN achats.demandes_achat d ON d.id=c.demande_id
            JOIN achats.utilisateurs u ON u.id=d.demandeur_id JOIN achats.departements dep ON dep.id=d.departement_id
            JOIN achats.offres_fournisseur o ON o.id=c.offre_id JOIN achats.fournisseurs f ON f.id=o.fournisseur_id
            JOIN achats.utilisateurs choix_par ON choix_par.id=c.choisi_par_id
            JOIN achats.roles role_choix ON role_choix.id=choix_par.role_id
            JOIN LATERAL (
                SELECT r.code AS role_attendu,s.code AS statut
                  FROM achats.validations_montant vm
                  JOIN achats.roles r ON r.id=vm.role_validateur_id
                  JOIN achats.statuts_demande s ON s.id=vm.statut_id
                 WHERE vm.demande_id=d.id
                 ORDER BY vm.numero_tentative DESC LIMIT 1
            ) validation ON validation.statut='VALIDE' AND validation.role_attendu=role_choix.code
            LEFT JOIN achats.decisions_direction dd ON dd.choix_offre_id=c.id
            WHERE c.id=? AND c.actif=true AND dd.id IS NULL
            """,choixId);
        if(res.isEmpty()) throw new BusinessRuleException("Choix d'offre introuvable ou déjà traité.");
        return res.get(0);
    }
    @Transactional(readOnly=true)
    public List<Map<String,Object>> lignesOffre(Long choixId) {
        return jdbc.queryForList("""
          SELECT a.nom AS article,dal.designation,dal.quantite,ofl.prix_unitaire_ht,ofl.taux_tva,
            (dal.quantite*ofl.prix_unitaire_ht)::numeric(16,2) AS montant_ht,
            (dal.quantite*ofl.prix_unitaire_ht*(1+ofl.taux_tva/100))::numeric(16,2) AS montant_ttc
          FROM achats.choix_offres c JOIN achats.offres_fournisseur_lignes ofl ON ofl.offre_id=c.offre_id
          JOIN achats.demandes_achat_lignes dal ON dal.id=ofl.demande_ligne_id
          JOIN achats.articles a ON a.id=dal.article_id WHERE c.id=? ORDER BY dal.numero_ligne
          """,choixId);
    }
    @Transactional(readOnly=true) public List<Map<String,Object>> demandes(){return jdbc.queryForList("SELECT v.*,t.total_min,t.total_max FROM achats.v_demandes_achat v LEFT JOIN achats.v_demandes_achat_totaux t ON t.demande_id=v.id ORDER BY v.date_demande DESC");}
    @Transactional(readOnly=true) public Map<String,Object> demande(Long id){return one("SELECT v.*,t.total_min,t.total_max FROM achats.v_demandes_achat v LEFT JOIN achats.v_demandes_achat_totaux t ON t.demande_id=v.id WHERE v.id=?",id,"Demande introuvable.");}
    @Transactional(readOnly=true) public List<Map<String,Object>> lignesDemande(Long id){return jdbc.queryForList("SELECT * FROM achats.v_lignes_demande_achat WHERE id_demande=(SELECT code FROM achats.demandes_achat WHERE id=?) ORDER BY numero_ligne",id);}
    @Transactional(readOnly=true) public List<Map<String,Object>> historiqueDemande(Long id){return jdbc.queryForList("""
      SELECT h.date_evenement,e.libelle AS etat,s.libelle AS statut,u.nom AS utilisateur,r.libelle AS role,h.commentaire
      FROM achats.historique_demandes h LEFT JOIN achats.etats_achat e ON e.id=h.etat_id
      LEFT JOIN achats.statuts_demande s ON s.id=h.statut_id LEFT JOIN achats.utilisateurs u ON u.id=h.utilisateur_id
      LEFT JOIN achats.roles r ON r.id=h.role_id WHERE h.demande_id=? ORDER BY h.date_evenement,h.id
      """,id);}
    @Transactional(readOnly=true) public List<Map<String,Object>> validationsDemande(Long id){return jdbc.queryForList("SELECT * FROM achats.v_validation_montant WHERE id_demande=(SELECT code FROM achats.demandes_achat WHERE id=?) ORDER BY assigne_le",id);}
    @Transactional(readOnly=true) public List<Map<String,Object>> commandes(){return jdbc.queryForList("SELECT * FROM achats.v_bons_commande ORDER BY date_creation DESC");}
    @Transactional(readOnly=true) public Map<String,Object> commande(Long id){return one("SELECT * FROM achats.v_bons_commande WHERE id=?",id,"Bon de commande introuvable.");}
    @Transactional(readOnly=true) public List<Map<String,Object>> lignesCommande(Long id){return jdbc.queryForList("SELECT * FROM achats.v_bons_commande_lignes WHERE id_bon_commande=(SELECT code FROM achats.bons_commande WHERE id=?)",id);}
    @Transactional(readOnly=true) public List<Map<String,Object>> receptions(){return jdbc.queryForList("SELECT * FROM achats.v_bons_reception ORDER BY date_reception DESC,id DESC");}
    @Transactional(readOnly=true) public List<Map<String,Object>> factures(){return jdbc.queryForList("SELECT * FROM achats.v_factures ORDER BY date_facture DESC,id DESC");}
    @Transactional(readOnly=true) public Map<String,Object> facture(Long id){return one("SELECT * FROM achats.v_factures WHERE id=?",id,"Facture introuvable.");}
    @Transactional(readOnly=true) public List<Map<String,Object>> lignesFacture(Long id){return jdbc.queryForList("SELECT * FROM achats.v_facture_lignes WHERE id_facture=(SELECT code FROM achats.factures WHERE id=?)",id);}
    @Transactional(readOnly=true) public List<Map<String,Object>> paiements(){return jdbc.queryForList("SELECT * FROM achats.v_paiements ORDER BY date_paiement DESC,id DESC");}
    @Transactional(readOnly=true) public Map<String,Object> paiement(Long id){return one("SELECT * FROM achats.v_paiements_details WHERE id=?",id,"Paiement introuvable.");}
    @Transactional(readOnly=true) public List<Map<String,Object>> articlesActifs(){return jdbc.queryForList("SELECT id,code,nom FROM achats.articles WHERE actif=true ORDER BY nom");}
    @Transactional(readOnly=true) public List<Map<String,Object>> centresCoutActifs(Long departementId){return jdbc.queryForList("SELECT id,code,libelle FROM achats.centres_de_cout WHERE actif=true AND departement_id=? ORDER BY libelle",departementId);}
    @Transactional(readOnly=true) public Long departementUtilisateur(String login){return jdbc.queryForObject("SELECT departement_id FROM achats.utilisateurs WHERE nom_utilisateur=? AND actif=true",Long.class,login);}

    @Override @Transactional
    public void decider(String login, DecisionDirectionForm form) {
        if(!"ACCEPTER".equals(form.decision()) && !"REFUSER".equals(form.decision())) throw new BusinessRuleException("Décision non autorisée.");
        var acteur=utilisateurs.findByNomUtilisateur(login).orElseThrow(()->new BusinessRuleException("Utilisateur introuvable."));
        if(!Boolean.TRUE.equals(acteur.getActif()) || acteur.getRole()==null || !"DIRECTION".equals(acteur.getRole().getCode())) throw new BusinessRuleException("Accès réservé à la Direction.");
        jdbc.queryForObject("""
            SELECT d.id FROM achats.demandes_achat d JOIN achats.choix_offres c ON c.demande_id=d.id
            WHERE c.id=? FOR UPDATE OF d
            """, Long.class, form.choixOffreId());
        var choix=detailOffre(form.choixOffreId());
        jdbc.queryForObject("SELECT id FROM achats.choix_offres WHERE id=? AND actif=true FOR UPDATE",Long.class,form.choixOffreId());
        jdbc.update("INSERT INTO achats.decisions_direction(choix_offre_id,decision,decide_par_id,date_decision,commentaire) VALUES (?,?,?,?,?)",
            form.choixOffreId(),form.decision(),acteur.getId(),OffsetDateTime.now(),form.commentaire()==null?"":form.commentaire().trim());
        Long demandeId=((Number)choix.get("demande_id")).longValue();
        workflow.enregistrer(demandeId, "DIRECTION_" + form.choixOffreId(), "VALIDATION_OFFRE",
                "ACCEPTER".equals(form.decision()) ? "VALIDE" : "REFUSE", acteur.getId(), form.commentaire());
        Long roleAchat=jdbc.queryForObject("SELECT id FROM achats.roles WHERE code='SERVICE_ACHAT'",Long.class);
        jdbc.update("INSERT INTO achats.notifications(destinataire_role_id,demande_id,message) VALUES (?,?,?)",roleAchat,demandeId,"Décision Direction " + form.decision() + " pour la demande " + choix.get("id_demande") + ".");
        jdbc.update("INSERT INTO achats.notifications(destinataire_user_id,demande_id,message) SELECT demandeur_id,?,? FROM achats.demandes_achat WHERE id=?",demandeId,"Votre demande a été " + ("ACCEPTER".equals(form.decision())?"acceptée":"refusée") + " par la Direction.",demandeId);
    }
    private Map<String,Object> one(String sql,Long id,String message){var r=jdbc.queryForList(sql,id);if(r.isEmpty())throw new BusinessRuleException(message);return r.get(0);}
}
