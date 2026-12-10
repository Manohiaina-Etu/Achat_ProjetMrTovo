package mg.entreprise.gestionachats.service;

import mg.entreprise.gestionachats.entity.Paiement;
import mg.entreprise.gestionachats.repository.FactureRepository;
import mg.entreprise.gestionachats.repository.PaiementRepository;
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

    @Transactional(readOnly = true)
    public Map<String, Object> facture(Long id) {
        return jdbc.queryForMap("select vf.*,f.commentaire from achats.v_factures vf join achats.factures f on f.id=vf.id where vf.id = ?", id);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> avoirs() {
        return jdbc.queryForList("select * from achats.v_avoirs order by date_avoir desc, id desc");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> paiements() {
        return jdbc.queryForList("select * from achats.v_paiements_details order by date_paiement desc, id desc");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> paiement(Long id) {
        return jdbc.queryForMap("select * from achats.v_paiements_details where id=?", id);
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
                         order by bc.code desc
                        """);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> lignesFacturables(Long commandeId) {
        return jdbc.queryForList(
                """
                        select brl.id as reception_ligne_id, br.id as reception_id, br.code as reception,
                               a.nom as article, a.id as article_id,
                               (brl.quantite_acceptee-coalesce((select sum(fl.quantite) from achats.facture_lignes fl where fl.bon_reception_ligne_id=brl.id),0)) as quantite_restante,
                               bcl.prix_unitaire_ht, bcl.taux_tva
                          from achats.bons_reception br
                          join achats.bons_reception_lignes brl on brl.bon_reception_id=br.id
                          join achats.bons_commande bc on bc.id=br.bon_commande_id
                          join achats.bons_commande_lignes bcl on bcl.id=brl.bon_commande_ligne_id
                          join achats.demandes_achat_lignes dal on dal.id=bcl.demande_ligne_id
                          join achats.articles a on a.id=dal.article_id
                         where bc.id=? and brl.quantite_acceptee > coalesce((select sum(fl.quantite) from achats.facture_lignes fl where fl.bon_reception_ligne_id=brl.id),0)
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
                               coalesce((select sum(al.quantite) from achats.avoir_lignes al join achats.avoirs av on av.id=al.avoir_id where al.facture_ligne_id=fl.id and av.statut<>'ANNULE'),0) as quantite_creditee,
                               greatest(fl.quantite-coalesce((select sum(al.quantite) from achats.avoir_lignes al join achats.avoirs av on av.id=al.avoir_id where al.facture_ligne_id=fl.id and av.statut<>'ANNULE'),0),0) as quantite_restante
                          from achats.facture_lignes fl join achats.articles a on a.id=fl.article_id
                         where fl.facture_id=? order by fl.id
                        """,
                factureId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> receptionsFacture(Long factureId) {
        return jdbc.queryForList(
                "select br.code from achats.facture_bons_reception fbr join achats.bons_reception br on br.id=fbr.bon_reception_id where fbr.facture_id=? order by br.code",
                factureId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> facturesPourAvoir() {
        return jdbc.queryForList(
                "select id,id_facture,fournisseur,date_facture,montant_initial_ttc,reste_a_payer from achats.v_factures order by date_facture desc");
    }

    @Transactional
    public String creerFacture(Long commandeId, LocalDate date, String commentaire,
            List<Long> ligneReceptionIds, List<BigDecimal> quantites) {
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
        Map<String, Object> commande = jdbc.queryForMap("select fournisseur_id from achats.bons_commande where id=?",
                commandeId);
        String code = "FAC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Long factureId = jdbc.queryForObject(
                "insert into achats.factures(code,bon_commande_id,fournisseur_id,date_facture,commentaire) values(?,?,?,?,?) returning id",
                Long.class, code, commandeId, commande.get("fournisseur_id"), date,
                commentaire == null ? "" : commentaire);
        for (int i = 0; i < ligneReceptionIds.size(); i++) {
            Long ligneId = ligneReceptionIds.get(i);
            BigDecimal q = quantites.get(i);
            if (q == null || q.signum() <= 0) continue;
            Map<String, Object> ligne = jdbc.queryForMap(
                    """
                            select br.id as reception_id,br.bon_commande_id,bcl.prix_unitaire_ht,bcl.taux_tva,dal.article_id,
                                   brl.quantite_acceptee-coalesce((select sum(fl.quantite) from achats.facture_lignes fl where fl.bon_reception_ligne_id=brl.id),0) as reste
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
                "insert into achats.avoirs(code,facture_id,bon_reception_id,bon_retour_id,date_avoir,motif,commentaire,statut,cree_par_id) values(?,?,?,?,?,?,?,'VALIDE',?) returning id",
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
            Map<String, Object> line = jdbc.queryForMap(
                    "select facture_id,quantite,prix_unitaire_ht,taux_tva from achats.facture_lignes where id=?",
                    lineId);
            if (!factureId.equals(((Number) line.get("facture_id")).longValue()))
                throw new IllegalArgumentException("La ligne choisie ne dÃ©pend pas de la facture.");
            if (bonRetourId != null) {
                Long receptionLine = jdbc.queryForObject(
                        "select brl.id from achats.bons_retour_lignes brtl join achats.bons_reception_lignes brl on brl.id=brtl.bon_reception_ligne_id join achats.facture_lignes fl on fl.bon_reception_ligne_id=brl.id where brtl.bon_retour_id=? and fl.id=?",
                        Long.class, bonRetourId, lineId);
                if (receptionLine == null)
                    throw new IllegalArgumentException("La ligne ne correspond pas au bon de retour sÃ©lectionnÃ©.");
            }
            jdbc.update(
                    "insert into achats.avoir_lignes(avoir_id,facture_ligne_id,quantite,prix_unitaire_ht,taux_tva) values(?,?,?,?,?)",
                    avoirId, lineId, q, line.get("prix_unitaire_ht"), line.get("taux_tva"));
        }
        return code;
    }

    @Transactional
    public Paiement enregistrerPaiement(Long factureId, LocalDate date, String mode,
            String reference, BigDecimal montant, String justificatif,
            String commentaire, Long utilisateurId) {
        var facture = factures.findById(factureId)
                .orElseThrow(() -> new IllegalArgumentException("Facture inconnue : " + factureId));
        if (date == null || date.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("La date du paiement est invalide.");
        if (!List.of("ESPECES", "VIREMENT_BANCAIRE", "CHEQUE").contains(mode))
            throw new IllegalArgumentException("Mode de paiement non pris en charge.");
        if (montant == null || montant.signum() <= 0)
            throw new IllegalArgumentException("Le montant doit Ãªtre supÃ©rieur Ã  zÃ©ro.");
        BigDecimal reste = jdbc.queryForObject("select reste_a_payer from achats.v_factures where id = ?",
                BigDecimal.class, factureId);
        BigDecimal paiementsEnAttente = jdbc.queryForObject(
                "select coalesce(sum(montant_paye),0) from achats.paiements where facture_id=? and statut='EN_ATTENTE'",
                BigDecimal.class, factureId);
        if (montant.compareTo(reste.subtract(paiementsEnAttente).max(BigDecimal.ZERO)) > 0)
            throw new IllegalArgumentException("Le montant dÃ©passe le reste Ã  payer disponible.");

        Paiement p = new Paiement();
        p.setCode("PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        p.setFactureId(facture.getId());
        p.setDatePaiement(date);
        p.setModePaiement(mode);
        p.setReferenceTransaction(reference);
        p.setMontantPaye(montant);
        p.setStatut("EN_ATTENTE");
        p.setJustificatif(justificatif);
        p.setCommentaire(commentaire == null ? "" : commentaire);
        p.setCreeParId(utilisateurId);
        return paiements.save(p);
    }
}

