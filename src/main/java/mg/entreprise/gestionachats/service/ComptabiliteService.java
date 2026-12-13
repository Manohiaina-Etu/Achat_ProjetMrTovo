package mg.entreprise.gestionachats.service;

import mg.entreprise.gestionachats.entity.paiement.Paiement;
import mg.entreprise.gestionachats.repository.facture.FactureRepository;
import mg.entreprise.gestionachats.repository.paiement.PaiementRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

@Service
public class ComptabiliteService {
    private final JdbcTemplate jdbc;
    private final FactureRepository factures;
    private final PaiementRepository paiements;

    public ComptabiliteService(JdbcTemplate jdbc, FactureRepository factures, PaiementRepository paiements) {
        this.jdbc = jdbc;
        this.factures = factures;
        this.paiements = paiements;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> factures() {
        return jdbc.queryForList("select * from achats.v_factures order by date_facture desc, id desc");
    }

    /** Factures consultables par Finance; les pièces bloquées ou annulées restent hors de sa file. */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> facturesFinance(String statut) {
        Set<String> statutsPermis = Set.of("ENREGISTREE", "A_TRAITER_FINANCE", "PAIEMENT_AUTORISE",
                "PARTIELLEMENT_PAYEE", "PAYEE", "REFUSEE");
        if (statut != null && !statut.isBlank()) {
            if (!statutsPermis.contains(statut)) throw new IllegalArgumentException("Filtre de statut inconnu.");
            return jdbc.queryForList("select * from achats.v_factures where statut=? order by date_facture desc,id desc", statut);
        }
        return jdbc.queryForList("select * from achats.v_factures where statut in ('ENREGISTREE','A_TRAITER_FINANCE','PAIEMENT_AUTORISE','PARTIELLEMENT_PAYEE','PAYEE','REFUSEE') order by date_facture desc,id desc");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> facture(Long id) {
        return jdbc.queryForMap("""
            select vf.*,f.commentaire,f.date_creation,f.commentaire_decision_finance,f.decision_finance_le,
                   financeur.nom as decision_finance_par,comptable.nom as enregistre_par
              from achats.v_factures vf join achats.factures f on f.id=vf.id
              left join achats.utilisateurs financeur on financeur.id=f.decision_finance_par_id
              left join achats.utilisateurs comptable on comptable.id=f.cree_par_id
             where vf.id=?
            """, id);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> facturePayableFinance(Long id) {
        return jdbc.queryForMap("""
            select * from achats.v_factures
             where id=? and statut in ('PAIEMENT_AUTORISE','PARTIELLEMENT_PAYEE') and reste_a_payer>0
            """, id);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> avoirs() {
        return jdbc.queryForList("""
            select v.*, a.valide_par_id, a.date_decision, a.commentaire_validation
              from achats.v_avoirs v join achats.avoirs a on a.id=v.id
             order by v.date_avoir desc, v.id desc
            """);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> avoirsFacture(Long factureId) {
        return jdbc.queryForList("""
            select v.*,a.valide_par_id,a.date_decision,a.commentaire_validation
              from achats.v_avoirs v join achats.avoirs a on a.id=v.id
             where a.facture_id=? order by a.date_avoir,a.id
            """, factureId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> paiements() {
        return jdbc.queryForList("""
            select v.*, p.facture_id, p.valide_par_id, p.date_decision, p.commentaire_validation
              from achats.v_paiements_details v join achats.paiements p on p.id=v.id
             order by v.date_paiement desc, v.id desc
            """);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> paiementsFinance() {
        return jdbc.queryForList("""
            select v.*,p.facture_id,p.reference_transaction,p.cree_par_id,p.cree_le,
                   p.comptabilise_par_id,p.comptabilise_le,p.reference_comptable,
                   exists(select 1 from achats.justificatifs_paiement j where j.paiement_id=p.id) as preuve_fichier
              from achats.v_paiements_details v
              join achats.paiements p on p.id=v.id
              join achats.utilisateurs u on u.id=p.cree_par_id
              join achats.roles r on r.id=u.role_id
             where r.code='FINANCE'
             order by v.date_paiement desc,v.id desc
            """);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> avoirsAValider() {
        return jdbc.queryForList("""
            select a.id, a.code, f.code as facture, fo.nom as fournisseur, a.date_avoir,
                   a.motif, a.commentaire, u.nom as cree_par, retour.code as bon_retour,
                   string_agg(art.nom || ' × ' || al.quantite, ', ' order by art.nom) as articles,
                   coalesce(sum(al.quantite * al.prix_unitaire_ht * (1 + al.taux_tva / 100)), 0)::numeric(16,2) as montant_ttc
              from achats.avoirs a join achats.factures f on f.id=a.facture_id
              join achats.utilisateurs u on u.id=a.cree_par_id
              join achats.fournisseurs fo on fo.id=f.fournisseur_id
              left join achats.bons_retour retour on retour.id=a.bon_retour_id
              left join achats.avoir_lignes al on al.avoir_id=a.id
              left join achats.facture_lignes fl on fl.id=al.facture_ligne_id
              left join achats.articles art on art.id=fl.article_id
             where a.statut='EN_ATTENTE'
             group by a.id, f.code, fo.nom, u.nom, retour.code
             order by a.cree_le, a.id
            """);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> facturesAValiderFinance() {
        return jdbc.queryForList("select * from achats.v_factures where statut in ('ENREGISTREE','A_TRAITER_FINANCE') order by date_facture,id");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> facturesAutorisables() {
        return jdbc.queryForList("select * from achats.v_factures where statut in ('PAIEMENT_AUTORISE','PARTIELLEMENT_PAYEE') and reste_a_payer>0 order by date_facture,id");
    }

    @Transactional
    public void deciderFactureFinance(Long factureId, Long financeurId, boolean autoriser, String commentaire) {
        verifierFinanceurDistinct(financeurId);
        if (!autoriser && safe(commentaire).isBlank())
            throw new IllegalArgumentException("Un motif est obligatoire pour refuser le paiement de la facture.");
        int modifie = jdbc.update("""
            update achats.factures set statut=?, decision_finance_par_id=?, decision_finance_le=current_timestamp,
                   commentaire_decision_finance=?
             where id=? and statut in ('ENREGISTREE','A_TRAITER_FINANCE')
            """, autoriser ? "PAIEMENT_AUTORISE" : "REFUSEE", financeurId, safe(commentaire), factureId);
        if (modifie != 1) throw new IllegalArgumentException("Facture introuvable ou déjà traitée par Finance.");
        jdbc.update("""
            insert into achats.historique_factures(facture_id,evenement_code,statut,utilisateur_id,commentaire)
            values(?,?,?,?,?)
            """, factureId, "DECISION_FINANCE_" + (autoriser ? "AUTORISEE" : "REFUSEE"),
                autoriser ? "PAIEMENT_AUTORISE" : "REFUSEE", financeurId, safe(commentaire));
        jdbc.update("insert into achats.notifications(destinataire_role_id,message) select id,? from achats.roles where code='COMPTABLE'",
                "Finance a " + (autoriser ? "autorisé le paiement de la facture" : "refusé le paiement de la facture") + " #" + factureId + ".");
    }

    @Transactional
    public void comptabiliserPaiement(Long paiementId, Long comptableId, String referenceComptable, String commentaire) {
        Long autorise = jdbc.queryForObject("""
            select count(*) from achats.utilisateurs u join achats.roles r on r.id=u.role_id
             where u.id=? and u.actif=true and r.code='COMPTABLE'
            """, Long.class, comptableId);
        if (autorise == null || autorise != 1) throw new IllegalArgumentException("Seul un compte Comptable actif peut comptabiliser un paiement.");
        Map<String,Object> paiement = jdbc.queryForMap("select statut,justificatif,reference_transaction from achats.paiements where id=? for update", paiementId);
        if (!"EFFECTUE".equals(paiement.get("statut"))) throw new IllegalArgumentException("Seul un paiement effectué peut être comptabilisé.");
        String preuve = (String) paiement.get("justificatif");
        String reference = (String) paiement.get("reference_transaction");
        if (!aUnJustificatif(paiementId) && (preuve == null || preuve.isBlank()) && (reference == null || reference.isBlank()))
            throw new IllegalArgumentException("Aucune preuve de paiement vérifiable n’est disponible.");
        if (safe(referenceComptable).isBlank()) throw new IllegalArgumentException("La référence comptable est obligatoire.");
        int modifie = jdbc.update("""
            update achats.paiements set statut='COMPTABILISE',comptabilise_par_id=?,comptabilise_le=current_timestamp,
                   reference_comptable=?,commentaire=case when ?='' then commentaire else ? end
             where id=? and statut='EFFECTUE'
            """, comptableId, safe(referenceComptable), safe(commentaire), safe(commentaire), paiementId);
        if (modifie != 1) throw new IllegalArgumentException("Le paiement a déjà été comptabilisé.");
        jdbc.update("insert into achats.notifications(destinataire_role_id,message) select id,? from achats.roles where code='FINANCE'",
                "Le paiement " + paiementId + " a été comptabilisé par le Comptable.");
    }

    @Transactional
    public void deciderAvoir(Long avoirId, Long financeurId, boolean accepter, String commentaire) {
        verifierFinanceurDistinct(financeurId);
        if (accepter) {
            jdbc.queryForObject("select f.id from achats.avoirs a join achats.factures f on f.id=a.facture_id where a.id=? and a.statut='EN_ATTENTE' for update of f", Long.class, avoirId);
            verifierRetourAuMomentValidation(avoirId);
        }
        String nouveauStatut = accepter ? "VALIDE" : "REFUSE";
        int modifie = jdbc.update("""
            update achats.avoirs
               set statut=?, valide_par_id=?, date_decision=current_timestamp, commentaire_validation=?
             where id=? and statut='EN_ATTENTE' and cree_par_id<>?
            """, nouveauStatut, financeurId, safe(commentaire), avoirId, financeurId);
        if (modifie != 1) throw new IllegalArgumentException("Avoir introuvable, déjà traité ou créé par ce compte Finance.");
    }

    private void verifierRetourAuMomentValidation(Long avoirId) {
        Map<String,Object> avoir = jdbc.queryForMap("select bon_retour_id from achats.avoirs where id=? and statut='EN_ATTENTE' for update", avoirId);
        Long retourId = (Long) avoir.get("bon_retour_id");
        if (retourId == null) return;
        String statut = jdbc.queryForObject("select statut from achats.bons_retour where id=? for update", String.class, retourId);
        if (!List.of("VALIDE", "EFFECTUE").contains(statut))
            throw new IllegalArgumentException("Le bon de retour associé doit encore être validé pour approuver l’avoir.");
    }

    private void verifierFinanceurDistinct(Long financeurId) {
        Long autorise = jdbc.queryForObject("""
            select count(*) from achats.utilisateurs u join achats.roles r on r.id=u.role_id
             where u.id=? and u.actif=true and r.code='FINANCE'
            """, Long.class, financeurId);
        if (autorise == null || autorise != 1) throw new IllegalArgumentException("Seul un compte Finance actif peut traiter cette demande.");
    }

    private void verifierComptableActif(Long comptableId) {
        Long autorise = jdbc.queryForObject("""
            select count(*) from achats.utilisateurs u join achats.roles r on r.id=u.role_id
             where u.id=? and u.actif=true and r.code='COMPTABLE'
            """, Long.class, comptableId);
        if (autorise == null || autorise != 1)
            throw new IllegalArgumentException("Seul un compte Comptable actif peut enregistrer une facture.");
    }

    private String safe(String value) { return value == null ? "" : value.trim(); }

    @Transactional(readOnly = true)
    public Map<String, Object> paiement(Long id) {
        return jdbc.queryForMap("""
            select v.*,p.facture_id,p.cree_par_id,p.cree_le,p.reference_transaction,
                   financeur.nom as auteur_finance,role_auteur.libelle as role_auteur,
                   p.comptabilise_par_id,p.comptabilise_le,
                   p.reference_comptable,comptable.nom as comptabilise_par
              from achats.v_paiements_details v join achats.paiements p on p.id=v.id
              join achats.utilisateurs financeur on financeur.id=p.cree_par_id
              join achats.roles role_auteur on role_auteur.id=financeur.role_id
              left join achats.utilisateurs comptable on comptable.id=p.comptabilise_par_id
             where v.id=?
            """, id);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> paiementsFacture(Long factureId) {
        return jdbc.queryForList("""
            select v.*,p.facture_id,p.reference_transaction,p.comptabilise_par_id,
                   p.comptabilise_le,p.reference_comptable,
                   exists(select 1 from achats.justificatifs_paiement j where j.paiement_id=p.id) as preuve_fichier
              from achats.v_paiements_details v join achats.paiements p on p.id=v.id
             where p.facture_id=? order by p.date_paiement,p.id
            """, factureId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> commandesFacturables() {
        return jdbc.queryForList(
                """
                        select distinct bc.id,bc.code,fo.nom as fournisseur
                          from achats.bons_commande bc join achats.fournisseurs fo on fo.id=bc.fournisseur_id
                          join achats.bons_reception br on br.bon_commande_id=bc.id
                          join achats.bons_reception_lignes brl on brl.bon_reception_id=br.id
                         where brl.quantite_acceptee > coalesce((select sum(fl.quantite) from achats.facture_lignes fl where fl.bon_reception_ligne_id=brl.id),0)
                           + coalesce((select sum(rl.quantite_a_retourner) from achats.bons_retour_lignes rl join achats.bons_retour r on r.id=rl.bon_retour_id where rl.bon_reception_ligne_id=brl.id and r.statut in ('VALIDE','EFFECTUE')),0)
                         order by bc.code desc
                        """);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> lignesFacturables(Long commandeId) {
        return jdbc.queryForList(
                """
                        select brl.id as reception_ligne_id, br.id as reception_id, br.code as reception,
                               a.nom as article, a.id as article_id,
                               greatest(brl.quantite_acceptee-coalesce((select sum(fl.quantite) from achats.facture_lignes fl where fl.bon_reception_ligne_id=brl.id),0)-coalesce((select sum(rl.quantite_a_retourner) from achats.bons_retour_lignes rl join achats.bons_retour r on r.id=rl.bon_retour_id where rl.bon_reception_ligne_id=brl.id and r.statut in ('VALIDE','EFFECTUE')),0),0) as quantite_restante,
                               bcl.prix_unitaire_ht, bcl.taux_tva
                          from achats.bons_reception br
                          join achats.bons_reception_lignes brl on brl.bon_reception_id=br.id
                          join achats.bons_commande bc on bc.id=br.bon_commande_id
                          join achats.bons_commande_lignes bcl on bcl.id=brl.bon_commande_ligne_id
                          join achats.demandes_achat_lignes dal on dal.id=bcl.demande_ligne_id
                          join achats.articles a on a.id=dal.article_id
                         where bc.id=? and brl.quantite_acceptee > coalesce((select sum(fl.quantite) from achats.facture_lignes fl where fl.bon_reception_ligne_id=brl.id),0)
                           + coalesce((select sum(rl.quantite_a_retourner) from achats.bons_retour_lignes rl join achats.bons_retour r on r.id=rl.bon_retour_id where rl.bon_reception_ligne_id=brl.id and r.statut in ('VALIDE','EFFECTUE')),0)
                         order by br.date_reception,brl.id
                        """,
                commandeId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> lignesFacture(Long factureId) {
        return jdbc.queryForList(
                """
                        select fl.id, a.nom as article, fl.quantite, fl.prix_unitaire_ht, fl.taux_tva,
                               round(fl.quantite*fl.prix_unitaire_ht,2) as montant_ht,
                               round(fl.quantite*fl.prix_unitaire_ht*fl.taux_tva/100,2) as montant_tva,
                               round(fl.quantite*fl.prix_unitaire_ht*(1+fl.taux_tva/100),2) as montant_ttc,
                               coalesce((select sum(al.quantite) from achats.avoir_lignes al join achats.avoirs av on av.id=al.avoir_id where al.facture_ligne_id=fl.id and av.statut in ('EN_ATTENTE','VALIDE')),0) as quantite_creditee,
                               greatest(fl.quantite-coalesce((select sum(al.quantite) from achats.avoir_lignes al join achats.avoirs av on av.id=al.avoir_id where al.facture_ligne_id=fl.id and av.statut in ('EN_ATTENTE','VALIDE')),0),0) as quantite_restante
                          from achats.facture_lignes fl join achats.articles a on a.id=fl.article_id
                         where fl.facture_id=? order by fl.id
                        """,
                factureId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> lignesPourAvoir(Long factureId, Long bonRetourId) {
        var lignes = lignesFacture(factureId);
        if (bonRetourId == null) return lignes;
        var quantites = jdbc.queryForList("""
            select fl.id, greatest(rl.quantite_a_retourner - coalesce(sum(al.quantite)
                  filter (where av.statut in ('EN_ATTENTE','VALIDE')),0),0) as reste
            from achats.bons_retour_lignes rl
            join achats.bons_retour br on br.id=rl.bon_retour_id and br.statut in ('VALIDE','EFFECTUE')
            join achats.facture_lignes fl on fl.bon_reception_ligne_id=rl.bon_reception_ligne_id
            left join achats.avoirs av on av.bon_retour_id=br.id
            left join achats.avoir_lignes al on al.avoir_id=av.id and al.facture_ligne_id=fl.id
            where fl.facture_id=? and br.id=?
            group by fl.id, rl.quantite_a_retourner
            """, factureId, bonRetourId);
        var plafonds = new java.util.HashMap<Long, BigDecimal>();
        for (var ligne : quantites) plafonds.put((Long) ligne.get("id"), (BigDecimal) ligne.get("reste"));
        return lignes.stream().filter(l -> plafonds.containsKey(l.get("id"))).map(l -> {
            var resultat = new java.util.LinkedHashMap<>(l);
            BigDecimal reste = (BigDecimal) l.get("quantite_restante");
            resultat.put("quantite_restante", reste.min(plafonds.get(l.get("id"))));
            return (Map<String, Object>) resultat;
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> receptionsFacture(Long factureId) {
        return jdbc.queryForList(
                "select br.code from achats.facture_bons_reception fbr join achats.bons_reception br on br.id=fbr.bon_reception_id where fbr.facture_id=? order by br.code",
                factureId);
    }

    @Transactional(readOnly = true)
    public List<Map<String,Object>> historiqueFacture(Long factureId) {
        return jdbc.queryForList("""
            select h.date_evenement,h.evenement_code,h.statut,h.commentaire,u.nom as utilisateur,r.libelle as role
              from achats.historique_factures h
              left join achats.utilisateurs u on u.id=h.utilisateur_id
              left join achats.roles r on r.id=u.role_id
             where h.facture_id=? order by h.date_evenement,h.id
            """, factureId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> facturesPourAvoir() {
        return jdbc.queryForList(
                "select id,id_facture,fournisseur,date_facture,montant_initial_ttc,reste_a_payer from achats.v_factures order by date_facture desc");
    }

    @Transactional
    public String creerFacture(Long commandeId, LocalDate date, String commentaire,
            List<Long> ligneReceptionIds, List<BigDecimal> quantites, Long comptableId) {
        verifierComptableActif(comptableId);
        if (date == null || date.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date de facture invalide.");
        if (ligneReceptionIds == null || ligneReceptionIds.isEmpty() || quantites == null || ligneReceptionIds.size() != quantites.size())
            throw new IllegalArgumentException("SÃ©lectionnez au moins une ligne de rÃ©ception avec sa quantitÃ©.");
        if (quantites.stream().filter(java.util.Objects::nonNull).anyMatch(q -> q.signum() < 0))
            throw new IllegalArgumentException("Une quantité facturée ne peut pas être négative.");
        if (quantites.stream().filter(java.util.Objects::nonNull).noneMatch(q -> q.signum() > 0))
            throw new IllegalArgumentException("Saisissez au moins une quantité facturée supérieure à zéro.");
        Set<Long> uniques = new HashSet<>(ligneReceptionIds);
        if (uniques.size() != ligneReceptionIds.size())
            throw new IllegalArgumentException("Une ligne de rÃ©ception ne peut Ãªtre ajoutÃ©e deux fois.");
        jdbc.queryForObject("select id from achats.bons_commande where id=? for update", Long.class, commandeId);
        Map<String, Object> commande = jdbc.queryForMap("select fournisseur_id from achats.bons_commande where id=?",
                commandeId);
        String code = "FAC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Long factureId = jdbc.queryForObject(
                "insert into achats.factures(code,bon_commande_id,fournisseur_id,date_facture,commentaire,cree_par_id) values(?,?,?,?,?,?) returning id",
                Long.class, code, commandeId, commande.get("fournisseur_id"), date,
                commentaire == null ? "" : commentaire, comptableId);
        for (int i = 0; i < ligneReceptionIds.size(); i++) {
            Long ligneId = ligneReceptionIds.get(i);
            BigDecimal q = quantites.get(i);
            if (q == null || q.signum() <= 0) continue;
            Map<String, Object> ligne = jdbc.queryForMap(
                    """
                            select br.id as reception_id,br.bon_commande_id,bcl.prix_unitaire_ht,bcl.taux_tva,dal.article_id,
                                   brl.quantite_acceptee-coalesce((select sum(fl.quantite) from achats.facture_lignes fl where fl.bon_reception_ligne_id=brl.id),0)
                                     -coalesce((select sum(rl.quantite_a_retourner) from achats.bons_retour_lignes rl join achats.bons_retour r on r.id=rl.bon_retour_id where rl.bon_reception_ligne_id=brl.id and r.statut in ('VALIDE','EFFECTUE')),0) as reste
                              from achats.bons_reception_lignes brl join achats.bons_reception br on br.id=brl.bon_reception_id
                              join achats.bons_commande_lignes bcl on bcl.id=brl.bon_commande_ligne_id
                              join achats.demandes_achat_lignes dal on dal.id=bcl.demande_ligne_id where brl.id=?
                            """,
                    ligneId);
            if (!commandeId.equals(((Number) ligne.get("bon_commande_id")).longValue()))
                throw new IllegalArgumentException("La rÃ©ception sÃ©lectionnÃ©e ne correspond pas au bon de commande.");
            if (q.compareTo((BigDecimal) ligne.get("reste")) > 0)
                throw new IllegalArgumentException("Une quantitÃ© dÃ©passe le reste acceptÃ© Ã  facturer.");
            jdbc.update(
                    "insert into achats.facture_bons_reception(facture_id,bon_reception_id) values(?,?) on conflict do nothing",
                    factureId, ligne.get("reception_id"));
            jdbc.update(
                    "insert into achats.facture_lignes(facture_id,bon_reception_ligne_id,article_id,quantite,prix_unitaire_ht,taux_tva) values(?,?,?,?,?,?)",
                    factureId, ligneId, ligne.get("article_id"), q, ligne.get("prix_unitaire_ht"),
                    ligne.get("taux_tva"));
        }
        jdbc.update("insert into achats.notifications(destinataire_role_id,message) select id,? from achats.roles where code='FINANCE'",
                "Facture " + code + " enregistrée par le Comptable et disponible pour décision Finance.");
        jdbc.update("insert into achats.historique_factures(facture_id,evenement_code,statut,utilisateur_id,commentaire) values(?,'ENREGISTREE_TRANSMISE_FINANCE','A_TRAITER_FINANCE',?,?)",
                factureId, comptableId, "Facture fournisseur enregistrée et transmise à Finance pour contrôle.");
        return code;
    }

    @Transactional
    public String creerAvoir(Long factureId, LocalDate date, String motif, String commentaire,
            Long bonRetourId, List<Long> factureLigneIds, List<BigDecimal> quantites,
            Long utilisateurId) {
        if (date == null || date.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date d'avoir invalide.");
        if (motif == null || motif.isBlank() || factureLigneIds == null || factureLigneIds.isEmpty()
                || quantites == null || factureLigneIds.size() != quantites.size())
            throw new IllegalArgumentException("Indiquez le motif et au moins une ligne Ã  crÃ©diter.");
        if (quantites.stream().filter(java.util.Objects::nonNull).anyMatch(q -> q.signum() < 0))
            throw new IllegalArgumentException("Une quantité à créditer ne peut pas être négative.");
        if (quantites.stream().filter(java.util.Objects::nonNull).noneMatch(q -> q.signum() > 0))
            throw new IllegalArgumentException("Saisissez une quantité à créditer supérieure à zéro.");
        Long receptionId = null;
        if (bonRetourId != null)
            receptionId = jdbc.queryForObject("select bon_reception_id from achats.bons_retour where id=?", Long.class,
                    bonRetourId);
        String code = "AV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Long avoirId = jdbc.queryForObject(
                "insert into achats.avoirs(code,facture_id,bon_reception_id,bon_retour_id,date_avoir,motif,commentaire,statut,cree_par_id) values(?,?,?,?,?,?,?,'EN_ATTENTE',?) returning id",
                Long.class, code, factureId, receptionId, bonRetourId, date, motif.trim(),
                commentaire == null ? "" : commentaire, utilisateurId);
        Set<Long> uniques = new HashSet<>(factureLigneIds);
        if (uniques.size() != factureLigneIds.size())
            throw new IllegalArgumentException(
                    "Une ligne de facture ne peut Ãªtre crÃ©ditÃ©e deux fois dans le mÃªme avoir.");
        for (int i = 0; i < factureLigneIds.size(); i++) {
            Long lineId = factureLigneIds.get(i);
            BigDecimal q = quantites.get(i);
            if (q == null || q.signum() <= 0) continue;
            Map<String, Object> line = jdbc.queryForMap("select facture_id,quantite,prix_unitaire_ht,taux_tva,bon_reception_ligne_id from achats.facture_lignes where id=? for update", lineId);
            if (!factureId.equals(((Number) line.get("facture_id")).longValue()))
                throw new IllegalArgumentException("La ligne choisie ne dÃ©pend pas de la facture.");
            BigDecimal dejaCreditee = jdbc.queryForObject("""
                select coalesce(sum(al.quantite),0) from achats.avoir_lignes al
                join achats.avoirs av on av.id=al.avoir_id
                where al.facture_ligne_id=? and av.statut in ('EN_ATTENTE','VALIDE')
                """, BigDecimal.class, lineId);
            BigDecimal reste = ((BigDecimal) line.get("quantite")).subtract(dejaCreditee);
            if (q.compareTo(reste) > 0)
                throw new IllegalArgumentException("La quantité dépasse le reste créditable de cette ligne.");
            if (bonRetourId != null) {
                Long receptionLine = jdbc.queryForObject(
                        "select brl.id from achats.bons_retour_lignes brtl join achats.bons_reception_lignes brl on brl.id=brtl.bon_reception_ligne_id join achats.facture_lignes fl on fl.bon_reception_ligne_id=brl.id where brtl.bon_retour_id=? and fl.id=?",
                        Long.class, bonRetourId, lineId);
                if (receptionLine == null)
                    throw new IllegalArgumentException("La ligne ne correspond pas au bon de retour sÃ©lectionnÃ©.");
            }
            if (bonRetourId != null) {
                Map<String,Object> retour = jdbc.queryForMap("""
                    select brtl.quantite_a_retourner, br.statut
                      from achats.bons_retour_lignes brtl
                      join achats.bons_retour br on br.id=brtl.bon_retour_id
                     where brtl.bon_retour_id=? and brtl.bon_reception_ligne_id=?
                    """, bonRetourId, line.get("bon_reception_ligne_id"));
                if (!List.of("VALIDE", "EFFECTUE").contains(retour.get("statut")))
                    throw new IllegalArgumentException("Le bon de retour doit être validé avant la création de l’avoir.");
                BigDecimal dejaCrediteeRetour = jdbc.queryForObject("""
                    select coalesce(sum(al.quantite),0) from achats.avoir_lignes al
                    join achats.avoirs av on av.id=al.avoir_id
                    where av.bon_retour_id=? and al.facture_ligne_id=? and av.statut in ('EN_ATTENTE','VALIDE')
                    """, BigDecimal.class, bonRetourId, lineId);
                BigDecimal retourRestant = ((BigDecimal) retour.get("quantite_a_retourner")).subtract(dejaCrediteeRetour);
                if (q.compareTo(retourRestant) > 0)
                    throw new IllegalArgumentException("La quantité créditée dépasse celle du bon de retour.");
            }
            jdbc.update(
                    "insert into achats.avoir_lignes(avoir_id,facture_ligne_id,quantite,prix_unitaire_ht,taux_tva) values(?,?,?,?,?)",
                    avoirId, lineId, q, line.get("prix_unitaire_ht"), line.get("taux_tva"));
        }
        jdbc.update("""
            insert into achats.notifications(destinataire_role_id,message)
            select id, ? from achats.roles where code='COMPTABLE'
            """, "Avoir " + code + " enregistré et en attente de validation.");
        return code;
    }

    @Transactional
    public Paiement enregistrerPaiementAvecJustificatif(Long factureId, LocalDate date,
            String mode, String reference, BigDecimal montant, String justificatif,
            String commentaire, Long utilisateurId, org.springframework.web.multipart.MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            return enregistrerPaiement(factureId, date, mode, reference, montant, justificatif, commentaire, utilisateurId);
        }
        if (fichier.getSize() > 1048576) {
            throw new IllegalArgumentException("Le justificatif ne doit pas dépasser 1 Mo.");
        }
        byte[] contenu;
        try {
            contenu = fichier.getBytes();
        } catch (java.io.IOException e) {
            throw new IllegalArgumentException("Le justificatif n’a pas pu être lu.", e);
        }
        String signature = java.util.HexFormat.of().formatHex(contenu, 0, Math.min(8, contenu.length));
        String extension;
        if (signature.startsWith("255044462d")) extension = ".pdf";
        else if (signature.startsWith("89504e470d0a1a0a")) extension = ".png";
        else if (signature.startsWith("ffd8ff")) extension = ".jpg";
        else throw new IllegalArgumentException("Choisissez un justificatif PDF, PNG ou JPEG.");

        String nom = "justificatif" + extension;
        Paiement paiement = enregistrerPaiement(factureId, date, mode, reference, montant, nom, commentaire, utilisateurId);
        paiements.flush();
        jdbc.update("insert into achats.justificatifs_paiement(paiement_id, nom, contenu) values (?,?,?)",
                paiement.getId(), nom, contenu);
        return paiement;
    }

    @Transactional(readOnly = true)
    public boolean aUnJustificatif(Long paiementId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "select exists(select 1 from achats.justificatifs_paiement where paiement_id=?)",
                Boolean.class, paiementId));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> justificatif(Long paiementId) {
        return jdbc.queryForList("select nom, contenu from achats.justificatifs_paiement where paiement_id=?", paiementId)
                .stream().findFirst()
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Justificatif introuvable"));
    }

    @Transactional
    public Paiement enregistrerPaiement(Long factureId, LocalDate date, String mode,
            String reference, BigDecimal montant, String justificatif,
            String commentaire, Long utilisateurId) {
        verifierFinanceurDistinct(utilisateurId);
        var facture = factures.findById(factureId)
                .orElseThrow(() -> new IllegalArgumentException("Facture inconnue : " + factureId));
        String statutFacture = jdbc.queryForObject("select statut from achats.factures where id=? for update", String.class, factureId);
        if (!List.of("PAIEMENT_AUTORISE", "PARTIELLEMENT_PAYEE").contains(statutFacture))
            throw new IllegalArgumentException("Finance doit d’abord autoriser cette facture et elle doit avoir un solde restant.");
        if (date == null || date.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La date du paiement est invalide.");
        if (!List.of("ESPECES", "VIREMENT_BANCAIRE", "CHEQUE").contains(mode))
            throw new IllegalArgumentException("Mode de paiement non pris en charge.");
        if (montant == null || montant.signum() <= 0)
            throw new IllegalArgumentException("Le montant doit Ãªtre supÃ©rieur Ã  zÃ©ro.");
        BigDecimal reste = jdbc.queryForObject("select reste_a_payer from achats.v_factures where id = ?",
                BigDecimal.class, factureId);
        if (montant.compareTo(reste.max(BigDecimal.ZERO)) > 0)
            throw new IllegalArgumentException("Le montant dépasse le reste à payer disponible.");
        if ((reference == null || reference.isBlank()) && (justificatif == null || justificatif.isBlank()))
            throw new IllegalArgumentException("Une référence de transaction ou une preuve de paiement est obligatoire.");

        Paiement p = new Paiement();
        p.setCode("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setFactureId(facture.getId());
        p.setDatePaiement(date);
        p.setModePaiement(mode);
        p.setReferenceTransaction(reference);
        p.setMontantPaye(montant);
        p.setStatut("EFFECTUE");
        p.setJustificatif(justificatif);
        p.setCommentaire(commentaire == null ? "" : commentaire);
        p.setCreeParId(utilisateurId);
        Paiement enregistre = paiements.saveAndFlush(p);
        BigDecimal nouveauReste = reste.subtract(montant).max(BigDecimal.ZERO);
        String nouveauStatut = nouveauReste.signum() == 0 ? "PAYEE" : "PARTIELLEMENT_PAYEE";
        jdbc.update("update achats.factures set statut=? where id=? and statut in ('PAIEMENT_AUTORISE','PARTIELLEMENT_PAYEE')",
                nouveauStatut, factureId);
        jdbc.update("insert into achats.historique_factures(facture_id,evenement_code,statut,utilisateur_id,commentaire) values(?,?,?,?,?)",
                factureId, "PAIEMENT_EFFECTUE_" + enregistre.getCode(), nouveauStatut, utilisateurId,
                "Paiement " + enregistre.getCode() + " exécuté par Finance.");
        jdbc.update("insert into achats.notifications(destinataire_role_id,message) select id,? from achats.roles where code='COMPTABLE'",
                "Paiement " + enregistre.getCode() + " effectué par Finance, preuve disponible pour comptabilisation.");
        return enregistre;
    }
}

