package mg.entreprise.gestionachats.service.reception;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import mg.entreprise.gestionachats.dto.reception.BonReceptionForm;
import mg.entreprise.gestionachats.dto.reception.BonRetourForm;
import mg.entreprise.gestionachats.entity.reception.BonRetour;
import mg.entreprise.gestionachats.repository.reception.BonRetourRepository;
import mg.entreprise.gestionachats.repository.reception.BonReceptionRepository;
import mg.entreprise.gestionachats.repository.referentiel.UtilisateurRepository;
import mg.entreprise.gestionachats.service.integration.ConsultationStockPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import mg.entreprise.gestionachats.service.demande.DemandeWorkflowService;
import org.springframework.transaction.annotation.Transactional;

/** Règles d'écriture du magasin. Chaque opération stock et journal est atomique. */
@Service
public class MagasinWorkflowService implements BonReceptionService, BonRetourService,
        mg.entreprise.gestionachats.service.stock.StockService,
        ConsultationStockPort {
    private static final String[] MOTIFS = {"PRODUIT_ENDOMMAGE", "PRODUIT_DEFECTUEUX", "PRODUIT_NON_CONFORME", "PRODUIT_PERIME", "ERREUR_LIVRAISON", "AUTRE"};
    private final DemandeWorkflowService workflow;
    private final JdbcTemplate jdbc;
    private final BonReceptionRepository receptions;
    private final BonRetourRepository retours;
    private final UtilisateurRepository utilisateurs;

    public MagasinWorkflowService(JdbcTemplate jdbc, BonReceptionRepository receptions,
            BonRetourRepository retours, UtilisateurRepository utilisateurs, DemandeWorkflowService workflow) {
        this.workflow = workflow;
        this.jdbc = jdbc; this.receptions = receptions; this.retours = retours; this.utilisateurs = utilisateurs;
    }

    @Transactional(readOnly = true)
    public List<Map<String,Object>> livraisons() {
        return jdbc.queryForList("""
            SELECT bl.id, bl.code AS id_bon_livraison, bc.id AS bon_commande_id,
                   bc.code AS id_bon_commande, f.nom AS fournisseur, bl.date_prevue, bl.statut,
                   COALESCE(sum(bll.quantite_annoncee),0) AS quantite_annoncee
              FROM achats.bons_livraison bl JOIN achats.bons_commande bc ON bc.id=bl.bon_commande_id
              JOIN achats.fournisseurs f ON f.id=bc.fournisseur_id
              LEFT JOIN achats.bons_livraison_lignes bll ON bll.bon_livraison_id=bl.id
             WHERE bl.statut IN ('ATTENDUE','PARTIELLE')
             GROUP BY bl.id,bc.id,f.nom ORDER BY bl.date_prevue NULLS LAST,bl.id
            """);
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> commandesARecevoir() {
        return jdbc.queryForList("""
          SELECT bc.id,bc.code,f.nom AS fournisseur FROM achats.bons_commande bc
          JOIN achats.fournisseurs f ON f.id=bc.fournisseur_id
          WHERE EXISTS(SELECT 1 FROM achats.bons_commande_lignes bcl WHERE bcl.bon_commande_id=bc.id
            AND COALESCE((SELECT sum(bll.quantite_annoncee) FROM achats.bons_livraison_lignes bll JOIN achats.bons_livraison bl ON bl.id=bll.bon_livraison_id WHERE bll.bon_commande_ligne_id=bcl.id AND bl.statut<>'ANNULEE'),bcl.quantite)
              >COALESCE((SELECT sum(brl.quantite_recue) FROM achats.bons_reception_lignes brl WHERE brl.bon_commande_ligne_id=bcl.id),0))
          ORDER BY bc.date_creation DESC
          """);
    }

    @Transactional(readOnly = true)
    public List<Map<String,Object>> lignesCommande(Long bonCommandeId) {
        return jdbc.queryForList("""
            SELECT bcl.id AS bon_commande_ligne_id, a.nom AS article,
                   bcl.quantite AS quantite_commandee,
                   COALESCE((SELECT sum(brl.quantite_recue) FROM achats.bons_reception_lignes brl
                     WHERE brl.bon_commande_ligne_id=bcl.id),0) AS quantite_deja_recue,
                   GREATEST(LEAST(bcl.quantite,COALESCE((SELECT sum(bll.quantite_annoncee) FROM achats.bons_livraison_lignes bll
                     JOIN achats.bons_livraison bl ON bl.id=bll.bon_livraison_id WHERE bll.bon_commande_ligne_id=bcl.id AND bl.statut<>'ANNULEE'),bcl.quantite))
                     -COALESCE((SELECT sum(brl.quantite_recue) FROM achats.bons_reception_lignes brl WHERE brl.bon_commande_ligne_id=bcl.id),0),0) AS quantite_restante
              FROM achats.bons_commande_lignes bcl
              JOIN achats.demandes_achat_lignes dal ON dal.id=bcl.demande_ligne_id
              JOIN achats.articles a ON a.id=dal.article_id
             WHERE bcl.bon_commande_id=? ORDER BY bcl.id
            """, bonCommandeId);
    }

    @Transactional(readOnly = true)
    public List<Map<String,Object>> receptions() {
        return jdbc.queryForList("SELECT * FROM achats.v_bons_reception ORDER BY date_reception DESC,id DESC");
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> receptionsMagasin(String login) {
        var user=utilisateurMagasin(login);
        return jdbc.queryForList("""
          SELECT v.* FROM achats.v_bons_reception v JOIN achats.bons_reception br ON br.id=v.id
          JOIN achats.utilisateurs createur ON createur.id=br.cree_par_id
          WHERE createur.departement_id=? ORDER BY v.date_reception DESC,v.id DESC
          """,user.getDepartementId());
    }
    @Transactional(readOnly = true)
    public Map<String,Object> reception(Long id) {
        var rows=jdbc.queryForList("SELECT * FROM achats.v_bons_reception WHERE id=?",id);
        if(rows.isEmpty()) throw new BusinessRuleException("Bon de réception introuvable.");
        return rows.get(0);
    }
    @Transactional(readOnly = true)
    public Map<String,Object> receptionMagasin(Long id,String login) {
        var user=utilisateurMagasin(login);var rec=reception(id);
        Integer accessible=jdbc.queryForObject("SELECT count(*) FROM achats.bons_reception br JOIN achats.utilisateurs u ON u.id=br.cree_par_id WHERE br.id=? AND u.departement_id=?",Integer.class,id,user.getDepartementId());
        if(accessible==0) throw new BusinessRuleException("Bon de réception hors du périmètre de votre magasin.");
        return rec;
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> lignesReception(String code) {
        return jdbc.queryForList("SELECT * FROM achats.v_bons_reception_lignes WHERE id_bon_reception=? ORDER BY article_code",code);
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> stock(Long departementId) {
        return jdbc.queryForList("""
          SELECT m.code AS magasin,a.code AS article_code,a.nom AS article,s.quantite_disponible,s.quantite_quarantaine,s.statut,s.mis_a_jour_le
          FROM achats.stocks s JOIN achats.magasins m ON m.id=s.magasin_id JOIN achats.articles a ON a.id=s.article_id
          WHERE m.departement_id=? AND m.statut='ACTIF' ORDER BY a.nom
          """,departementId);
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> mouvements(Long departementId) {
        return jdbc.queryForList("""
          SELECT ms.date_mouvement,m.code AS magasin,a.nom AS article,ms.type_mouvement,ms.variation,ms.commentaire,u.nom AS utilisateur
          FROM achats.mouvements_stock ms JOIN achats.magasins m ON m.id=ms.magasin_id
          JOIN achats.articles a ON a.id=ms.article_id JOIN achats.utilisateurs u ON u.id=ms.utilisateur_id
          WHERE m.departement_id=? ORDER BY ms.date_mouvement DESC,ms.id DESC
          """,departementId);
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> receptionsUtilisablesRetour(String login) {
        var user=utilisateurMagasin(login);
        return jdbc.queryForList("""
          SELECT v.id,v.id_bon_reception,v.id_bon_commande,v.fournisseur,v.date_reception
          FROM achats.v_bons_reception v JOIN achats.bons_reception br ON br.id=v.id
          JOIN achats.utilisateurs u ON u.id=br.cree_par_id
          WHERE u.departement_id=? AND EXISTS (
            SELECT 1 FROM achats.bons_reception_lignes brl
            WHERE brl.bon_reception_id=br.id AND brl.quantite_acceptee > COALESCE((
              SELECT sum(rl.quantite_a_retourner) FROM achats.bons_retour_lignes rl
              JOIN achats.bons_retour retour ON retour.id=rl.bon_retour_id
              WHERE rl.bon_reception_ligne_id=brl.id AND retour.statut<>'ANNULE'
            ),0)
          ) ORDER BY v.date_reception DESC
          """,user.getDepartementId());
    }
    @Transactional(readOnly = true)
    public Map<String,Object> retour(String code) {
        var rows=jdbc.queryForList("SELECT * FROM achats.v_bons_retour WHERE id_bon_retour=?",code);
        if(rows.isEmpty()) throw new BusinessRuleException("Bon de retour introuvable.");
        return rows.get(0);
    }
    @Transactional(readOnly = true)
    public Map<String,Object> retourMagasin(String code,String login) {
        var user=utilisateurMagasin(login);var r=retour(code);
        Integer accessible=jdbc.queryForObject("SELECT count(*) FROM achats.bons_retour r JOIN achats.utilisateurs u ON u.id=r.cree_par_id WHERE r.code=? AND u.departement_id=?",Integer.class,code,user.getDepartementId());
        if(accessible==0) throw new BusinessRuleException("Bon de retour hors du périmètre de votre magasin.");
        return r;
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> lignesRetour(String code) {
        return jdbc.queryForList("SELECT * FROM achats.v_bons_retour_lignes WHERE id_bon_retour=? ORDER BY produit",code);
    }

    @Transactional(readOnly = true)
    public List<Map<String,Object>> historiqueRetour(String code) {
        return jdbc.queryForList("""
            SELECT h.date_evenement,h.statut_avant,h.statut_apres,h.commentaire,u.nom AS acteur,r.libelle AS role
              FROM achats.historique_bons_retour h
              JOIN achats.bons_retour br ON br.id=h.bon_retour_id
              JOIN achats.utilisateurs u ON u.id=h.acteur_id
              JOIN achats.roles r ON r.id=u.role_id
             WHERE br.code=? ORDER BY h.date_evenement,h.id
            """, code);
    }

    @Transactional
    public String creerReception(String login, BonReceptionForm form) {
        var user = utilisateurMagasin(login);
        jdbc.queryForObject("SELECT id FROM achats.bons_commande WHERE id=? FOR UPDATE", Long.class, form.bonCommandeId());
        var idMagasin = magasinPour(user.getDepartementId());
        String code = code("BR");
        Long receptionId = jdbc.queryForObject("""
            INSERT INTO achats.bons_reception(code,bon_commande_id,date_reception,remarque,cree_par_id)
            VALUES (?,?,?,?,?) RETURNING id
            """, Long.class, code, form.bonCommandeId(), form.dateReception(), clean(form.remarque()), user.getId());
        if(form.lignes().stream().noneMatch(l -> l.quantiteRecue().signum()>0))
            throw new BusinessRuleException("Saisis une quantité reçue positive pour enregistrer la réception.");
        for (var ligne : form.lignes()) {
            var commande = jdbc.queryForMap("""
                SELECT bcl.id,bcl.quantite,dal.article_id FROM achats.bons_commande_lignes bcl
                JOIN achats.demandes_achat_lignes dal ON dal.id=bcl.demande_ligne_id
                WHERE bcl.id=? AND bcl.bon_commande_id=? FOR UPDATE OF bcl
                """, ligne.bonCommandeLigneId(), form.bonCommandeId());
            BigDecimal recue = ligne.quantiteRecue();
            BigDecimal acceptee = ligne.quantiteAcceptee();
            BigDecimal refusee = ligne.quantiteRefusee();
            if (recue.signum() < 0 || acceptee.signum() < 0 || refusee.signum() < 0 || acceptee.add(refusee).compareTo(recue)>0)
                throw new BusinessRuleException("Les quantités acceptée et refusée doivent être positives et ne pas dépasser la quantité reçue.");
            BigDecimal cumule = jdbc.queryForObject("SELECT COALESCE(sum(quantite_recue),0) FROM achats.bons_reception_lignes WHERE bon_commande_ligne_id=?", BigDecimal.class, ligne.bonCommandeLigneId());
            if (cumule.add(recue).compareTo((BigDecimal)commande.get("quantite")) > 0)
                throw new BusinessRuleException("La quantité reçue dépasse le reliquat de la ligne commandée.");
            BigDecimal annoncee=jdbc.queryForObject("""
                SELECT sum(bll.quantite_annoncee) FROM achats.bons_livraison_lignes bll
                JOIN achats.bons_livraison bl ON bl.id=bll.bon_livraison_id
                WHERE bl.bon_commande_id=? AND bl.statut<>'ANNULEE' AND bll.bon_commande_ligne_id=?
                """,BigDecimal.class,form.bonCommandeId(),ligne.bonCommandeLigneId());
            if(annoncee != null && cumule.add(recue).compareTo(annoncee)>0)
                throw new BusinessRuleException("La quantité reçue dépasse les quantités annoncées sur les bons de livraison.");
            Long ligneId = jdbc.queryForObject("""
                INSERT INTO achats.bons_reception_lignes(bon_reception_id,bon_commande_ligne_id,quantite_recue,quantite_acceptee,quantite_refusee,commentaire)
                VALUES (?,?,?,?,?,?) RETURNING id
                """, Long.class, receptionId, ligne.bonCommandeLigneId(), recue, acceptee, refusee, clean(ligne.commentaire()));
            if (acceptee.signum()>0) {
                Long articleId = ((Number)commande.get("article_id")).longValue();
                ajusterStock(idMagasin, articleId, acceptee);
                mouvement(idMagasin, articleId, ligneId, null, "RECEPTION", acceptee, user.getId(), "Réception " + code);
            }
        }
        Long demandeId = jdbc.queryForObject(
                "update achats.bons_commande set statut='BR' where id=? returning demande_id",
                Long.class, form.bonCommandeId());
        workflow.enregistrer(demandeId, "RECEPTION_" + receptionId, "BON_DE_RECEPTION",
                "VALIDE", user.getId(), form.remarque());
        notifierReception(receptionId, form.bonCommandeId(), code);
        return code;
    }
    @Override public String creer(String login,BonReceptionForm formulaire){return creerReception(login,formulaire);}
    @Override public String creer(String login,BonRetourForm formulaire){return creerRetour(login,formulaire);}
    @Override @Transactional(readOnly=true)
    public BigDecimal disponible(Long articleId){return jdbc.queryForObject("SELECT COALESCE(sum(s.quantite_disponible),0) FROM achats.stocks s JOIN achats.magasins m ON m.id=s.magasin_id WHERE s.article_id=? AND m.statut='ACTIF'",BigDecimal.class,articleId);}

    @Transactional(readOnly = true)
    public List<Map<String,Object>> listeRetours() {
        return jdbc.queryForList("SELECT * FROM achats.v_bons_retour ORDER BY date_creation DESC,id DESC");
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> listeRetoursMagasin(String login) {
        var user=utilisateurMagasin(login);
        return jdbc.queryForList("""
          SELECT v.* FROM achats.v_bons_retour v JOIN achats.bons_retour r ON r.id=v.id
          JOIN achats.utilisateurs u ON u.id=r.cree_par_id WHERE u.departement_id=? ORDER BY v.date_creation DESC,v.id DESC
          """,user.getDepartementId());
    }

    @Transactional(readOnly = true)
    public List<Map<String,Object>> lignesRetourDisponibles(Long bonReceptionId) {
        return jdbc.queryForList("""
            SELECT brl.id AS bon_reception_ligne_id,a.nom AS article,brl.quantite_acceptee,
              COALESCE(sum(CASE WHEN r.statut<>'ANNULE' THEN rl.quantite_a_retourner ELSE 0 END),0) AS quantite_reservee,
              GREATEST(brl.quantite_acceptee-COALESCE(sum(CASE WHEN r.statut<>'ANNULE' THEN rl.quantite_a_retourner ELSE 0 END),0),0) AS quantite_disponible
            FROM achats.bons_reception_lignes brl
            JOIN achats.bons_commande_lignes bcl ON bcl.id=brl.bon_commande_ligne_id
            JOIN achats.demandes_achat_lignes dal ON dal.id=bcl.demande_ligne_id
            JOIN achats.articles a ON a.id=dal.article_id
            LEFT JOIN achats.bons_retour_lignes rl ON rl.bon_reception_ligne_id=brl.id
            LEFT JOIN achats.bons_retour r ON r.id=rl.bon_retour_id
            WHERE brl.bon_reception_id=? GROUP BY brl.id,a.nom ORDER BY brl.id
            """, bonReceptionId);
    }
    @Transactional(readOnly = true)
    public List<Map<String,Object>> lignesRetourDisponibles(Long bonReceptionId,String login) {
        var user=utilisateurMagasin(login);assertReceptionDepartment(bonReceptionId,user.getDepartementId());
        return lignesRetourDisponibles(bonReceptionId);
    }

    @Transactional
    public String creerRetour(String login, BonRetourForm form) {
        var user = utilisateurMagasin(login);
        var reception = receptions.findById(form.bonReceptionId()).orElseThrow(() -> new BusinessRuleException("Bon de réception introuvable."));
        assertReceptionDepartment(form.bonReceptionId(),user.getDepartementId());
        jdbc.queryForObject("SELECT id FROM achats.bons_commande WHERE id=? FOR UPDATE", Long.class, reception.getBonCommandeId());
        Long magasinId = magasinPour(user.getDepartementId());
        Long magasinReception=magasinReception(form.bonReceptionId());
        if(!magasinId.equals(magasinReception)) throw new BusinessRuleException("Cette réception appartient à un autre magasin.");
        String motif = motif(form.motif());
        String code = code("RET");
        Long retourId = jdbc.queryForObject("""
            INSERT INTO achats.bons_retour(code,bon_reception_id,date_retour_prevue,motif,commentaire,cree_par_id)
            VALUES (?,?,?,?,?,?) RETURNING id
            """, Long.class, code, form.bonReceptionId(), form.dateRetourPrevue(), motif, clean(form.commentaire()), user.getId());
        jdbc.update("INSERT INTO achats.historique_bons_retour(bon_retour_id,statut_avant,statut_apres,acteur_id,commentaire) VALUES (?,NULL,'EN_ATTENTE',?,?)",
                retourId, user.getId(), clean(form.commentaire()));
        java.util.Set<Long> lignesDejaTraitees = new java.util.HashSet<>();
        for (var ligne : form.lignes()) {
            if (!lignesDejaTraitees.add(ligne.bonReceptionLigneId()))
                throw new BusinessRuleException("Une ligne de réception ne peut apparaître qu’une fois dans le bon de retour.");
            var rec = jdbc.queryForMap("SELECT id,quantite_acceptee FROM achats.bons_reception_lignes WHERE id=? AND bon_reception_id=? FOR UPDATE", ligne.bonReceptionLigneId(), form.bonReceptionId());
            BigDecimal reserve = jdbc.queryForObject("""
                SELECT COALESCE(sum(rl.quantite_a_retourner),0) FROM achats.bons_retour_lignes rl
                JOIN achats.bons_retour r ON r.id=rl.bon_retour_id
                WHERE rl.bon_reception_ligne_id=? AND r.statut<>'ANNULE'
                """, BigDecimal.class, ligne.bonReceptionLigneId());
            if (reserve.add(ligne.quantiteARetourner()).compareTo((BigDecimal)rec.get("quantite_acceptee"))>0)
                throw new BusinessRuleException("La quantité retournée dépasse la quantité acceptée encore disponible.");
            jdbc.update("INSERT INTO achats.bons_retour_lignes(bon_retour_id,bon_reception_ligne_id,quantite_a_retourner,motif,commentaire) VALUES (?,?,?,?,?)",
                retourId, ligne.bonReceptionLigneId(), ligne.quantiteARetourner(), motif(ligne.motif()), clean(ligne.commentaire()));
        }
        Long demandeId=jdbc.queryForObject("SELECT demande_id FROM achats.bons_commande WHERE id=?",Long.class,reception.getBonCommandeId());
        notificationRole("SERVICE_ACHAT", "Bon de retour " + code + " créé et en attente de validation.", demandeId, form.bonReceptionId());
        notificationRole("COMPTABLE", "Bon de retour " + code + " créé et en attente de validation.", demandeId, form.bonReceptionId());
        return code;
    }

    @Transactional
    public void transitionRetour(String login, String code, String action) {
        var user=utilisateurMagasin(login);
        BonRetour retour=retours.findByCode(code).orElseThrow(()->new BusinessRuleException("Bon de retour introuvable."));
        assertRetourDepartment(retour.getId(),user.getDepartementId());
        jdbc.queryForObject("SELECT id FROM achats.bons_commande WHERE id=(SELECT bon_commande_id FROM achats.bons_reception WHERE id=?) FOR UPDATE", Long.class, retour.getBonReceptionId());
        retour.setStatut(jdbc.queryForObject("SELECT statut FROM achats.bons_retour WHERE id=? FOR UPDATE",String.class,retour.getId()));
        String cible=switch(action){case "valider" -> "VALIDE";case "effectuer" -> "EFFECTUE";case "annuler" -> "ANNULE";default -> throw new BusinessRuleException("Action de retour inconnue.");};
        String statutAvant = retour.getStatut();
        if ("EFFECTUE".equals(statutAvant) || "ANNULE".equals(statutAvant)) throw new BusinessRuleException("Ce bon de retour est déjà terminé.");
        if ("VALIDE".equals(cible) && !"EN_ATTENTE".equals(statutAvant)) throw new BusinessRuleException("Seul un retour en attente peut être validé.");
        if ("EFFECTUE".equals(cible) && !"VALIDE".equals(statutAvant)) throw new BusinessRuleException("Le retour doit être validé avant son exécution.");
        if ("ANNULE".equals(cible) && "EFFECTUE".equals(statutAvant)) throw new BusinessRuleException("Un retour effectué ne peut pas être annulé.");
        Long magasinId=magasinPour(user.getDepartementId());
        if ("EFFECTUE".equals(cible)) {
            Long magasinReception=magasinReception(retour.getBonReceptionId());
            if(!magasinId.equals(magasinReception)) throw new BusinessRuleException("Ce retour appartient à un autre magasin.");
            var lignes=jdbc.queryForList("""
                SELECT rl.id,rl.quantite_a_retourner,brl.bon_commande_ligne_id,dal.article_id
                FROM achats.bons_retour_lignes rl JOIN achats.bons_reception_lignes brl ON brl.id=rl.bon_reception_ligne_id
                JOIN achats.bons_commande_lignes bcl ON bcl.id=brl.bon_commande_ligne_id
                JOIN achats.demandes_achat_lignes dal ON dal.id=bcl.demande_ligne_id WHERE rl.bon_retour_id=? FOR UPDATE OF rl
                """, retour.getId());
            for (var l:lignes){Long art=((Number)l.get("article_id")).longValue();BigDecimal qty=(BigDecimal)l.get("quantite_a_retourner");
                BigDecimal stock=stock(magasinId,art);
                if(stock.compareTo(qty)<0) throw new BusinessRuleException("Stock disponible insuffisant pour exécuter ce retour.");
                ajusterStock(magasinId,art,qty.negate()); mouvement(magasinId,art,null,((Number)l.get("id")).longValue(),"RETOUR_FOURNISSEUR",qty.negate(),user.getId(),"Retour " + code);
            }
        }
        retour.setStatut(cible); retours.save(retour);
        jdbc.update("INSERT INTO achats.historique_bons_retour(bon_retour_id,statut_avant,statut_apres,acteur_id,commentaire) VALUES (?,?,?,?,?)",
                retour.getId(), statutAvant, cible, user.getId(), "Transition " + statutAvant + " → " + cible);
        Long demandeId=jdbc.queryForObject("SELECT bc.demande_id FROM achats.bons_commande bc JOIN achats.bons_reception br ON br.bon_commande_id=bc.id WHERE br.id=?",Long.class,retour.getBonReceptionId());
        notificationRole("SERVICE_ACHAT", "Bon de retour " + code + " : " + cible + ".", demandeId, retour.getBonReceptionId());
        notificationRole("COMPTABLE", "Bon de retour " + code + " : " + cible + ".", demandeId, retour.getBonReceptionId());
    }

    private mg.entreprise.gestionachats.entity.referentiel.Utilisateur utilisateurMagasin(String login) {
        var user=utilisateurs.findByNomUtilisateur(login).orElseThrow(()->new BusinessRuleException("Utilisateur introuvable."));
        if (!Boolean.TRUE.equals(user.getActif()) || user.getRole()==null || !"MAGASIN".equals(user.getRole().getCode())) throw new BusinessRuleException("Accès réservé au rôle Magasin.");
        if(user.getDepartementId()==null) throw new BusinessRuleException("Aucun département n'est associé à cet utilisateur.");
        return user;
    }
    private Long magasinPour(Long dep) {
        List<Long> ids=jdbc.query("SELECT id FROM achats.magasins WHERE departement_id=? AND statut='ACTIF' ORDER BY id",(rs,n)->rs.getLong(1),dep);
        if(ids.isEmpty()) throw new BusinessRuleException("Aucun magasin actif n'est configuré pour votre département.");
        if(ids.size()>1) throw new BusinessRuleException("Plusieurs magasins sont configurés pour votre département; affectation à clarifier.");
        return ids.get(0);
    }
    private Long magasinReception(Long receptionId) {
        List<Long> ids=jdbc.query("""
          SELECT DISTINCT ms.magasin_id FROM achats.mouvements_stock ms
          JOIN achats.bons_reception_lignes brl ON brl.id=ms.ligne_reception_id
          WHERE brl.bon_reception_id=? AND ms.type_mouvement='RECEPTION'
          """,(rs,n)->rs.getLong(1),receptionId);
        if(ids.isEmpty()) throw new BusinessRuleException("Aucun mouvement de réception ne permet d’identifier le magasin de cette réception.");
        if(ids.size()>1) throw new BusinessRuleException("La réception est répartie entre plusieurs magasins; le retour doit être clarifié.");
        return ids.get(0);
    }
    private void assertReceptionDepartment(Long receptionId,Long departementId) {
        Integer count=jdbc.queryForObject("SELECT count(*) FROM achats.bons_reception br JOIN achats.utilisateurs u ON u.id=br.cree_par_id WHERE br.id=? AND u.departement_id=?",Integer.class,receptionId,departementId);
        if(count==0) throw new BusinessRuleException("Bon de réception hors du périmètre de votre magasin.");
    }
    private void assertRetourDepartment(Long retourId,Long departementId) {
        Integer count=jdbc.queryForObject("SELECT count(*) FROM achats.bons_retour r JOIN achats.utilisateurs u ON u.id=r.cree_par_id WHERE r.id=? AND u.departement_id=?",Integer.class,retourId,departementId);
        if(count==0) throw new BusinessRuleException("Bon de retour hors du périmètre de votre magasin.");
    }
    private void ajusterStock(Long magasin,Long article,BigDecimal delta) {
        jdbc.update("""
            INSERT INTO achats.stocks(magasin_id,article_id,quantite_disponible,statut,mis_a_jour_le)
            VALUES (?,?,GREATEST(?,0),CASE WHEN ?>0 THEN 'DISPONIBLE' ELSE 'INDISPONIBLE' END,CURRENT_TIMESTAMP)
            ON CONFLICT(magasin_id,article_id) DO UPDATE SET quantite_disponible=achats.stocks.quantite_disponible+?,
            statut=CASE WHEN achats.stocks.quantite_disponible+?>0 THEN 'DISPONIBLE' ELSE 'INDISPONIBLE' END,mis_a_jour_le=CURRENT_TIMESTAMP
            """,magasin,article,delta,delta,delta,delta);
    }
    private BigDecimal stock(Long magasin,Long article) { return jdbc.query("SELECT quantite_disponible FROM achats.stocks WHERE magasin_id=? AND article_id=? FOR UPDATE",rs->rs.next()?rs.getBigDecimal(1):BigDecimal.ZERO,magasin,article); }
    private void mouvement(Long magasin,Long article,Long rec,Long retour,String type,BigDecimal delta,Long user,String commentaire) {
        jdbc.update("INSERT INTO achats.mouvements_stock(magasin_id,article_id,ligne_reception_id,ligne_retour_id,type_mouvement,variation,utilisateur_id,commentaire) VALUES (?,?,?,?,?,?,?,?)",magasin,article,rec,retour,type,delta,user,commentaire);
    }
    private void notifierReception(Long br,Long bc,String code) {
        Long demande=jdbc.queryForObject("SELECT demande_id FROM achats.bons_commande WHERE id=?",Long.class,bc);
        notificationRole("SERVICE_ACHAT","Réception enregistrée : " + code + ".",demande,br);
        Long demandeur=jdbc.queryForObject("SELECT demandeur_id FROM achats.demandes_achat WHERE id=?",Long.class,demande);
        jdbc.update("INSERT INTO achats.notifications(destinataire_user_id,demande_id,bon_reception_id,message) VALUES (?,?,?,?)", demandeur,demande,br,"Réception enregistrée : " + code + ".");
    }
    private void notificationRole(String role,String message,Long demande,Long reception) {
        jdbc.update("INSERT INTO achats.notifications(destinataire_role_id,demande_id,bon_reception_id,message) SELECT id,?,?,? FROM achats.roles WHERE code=?",demande,reception,message,role);
    }
    private String motif(String value) { if(value==null) throw new BusinessRuleException("Motif de retour obligatoire.");String m=value.trim().toUpperCase();for(String allowed:MOTIFS)if(allowed.equals(m))return m;throw new BusinessRuleException("Motif de retour non autorisé."); }
    private String clean(String s) { return s==null?"":s.trim(); }
    private String code(String prefix) { return prefix + "-" + LocalDate.now().toString().replace("-","") + "-" + UUID.randomUUID().toString().substring(0,8).toUpperCase(); }
}
