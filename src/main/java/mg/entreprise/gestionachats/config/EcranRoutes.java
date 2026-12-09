package mg.entreprise.gestionachats.config;

import java.util.Map;

public final class EcranRoutes {
    private EcranRoutes() {}
    public static final Map<String,Map<String,String>> PAR_ROLE=Map.ofEntries(
        Map.entry("DEMANDEUR",Map.ofEntries(Map.entry("demandes","/demandes"),Map.entry("ajouter-demande","/demandes/nouvelle"),Map.entry("detail-demande","/demandes/detail"))),
        Map.entry("SERVICE_ACHAT",Map.ofEntries(Map.entry("demandes","/achats/demandes"),Map.entry("detail-achat","/achats/demandes/detail"),Map.entry("consulter-fournisseur","/achats/fournisseurs"),Map.entry("bons-commande","/achats/bons-commande"),Map.entry("creer-bc","/achats/bons-commande/nouveau"),Map.entry("detail-bc","/achats/bons-commande/detail"),Map.entry("bons-livraison","/achats/bons-livraison"))),
        Map.entry("FINANCE",Map.ofEntries(Map.entry("validation-demandes","/finance/validation-demandes"),Map.entry("detail-validation-demande","/finance/detail-validation-demande"),Map.entry("validation-offres","/finance/validation-offres"))),
        Map.entry("COMPTABLE",Map.ofEntries(Map.entry("validation-demandes","/comptable/validation-demandes"),Map.entry("detail-validation-demande","/comptable/detail-validation-demande"),Map.entry("validation-offres","/comptable/validation-offres"),Map.entry("factures","/comptable/factures"),Map.entry("ajouter-facture","/comptable/ajouter-facture"),Map.entry("detail-facture","/comptable/detail-facture"),Map.entry("ajouter-avoir","/comptable/ajouter-avoir"),Map.entry("paiements","/comptable/paiements"),Map.entry("ajouter-paiement","/comptable/ajouter-paiement"),Map.entry("detail-paiement","/comptable/detail-paiement"))),
        Map.entry("MAGASIN",Map.ofEntries(Map.entry("bons-reception","/magasin/bons-reception"),Map.entry("creer-bon-reception","/magasin/creer-bon-reception"),Map.entry("bons-retour","/magasin/bons-retour"),Map.entry("ajouter-bon-retour","/magasin/ajouter-bon-retour"),Map.entry("detail-bon-retour","/magasin/detail-bon-retour"))),
        Map.entry("DIRECTION",Map.ofEntries(Map.entry("demandes","/direction/demandes"),Map.entry("ajouter-demande","/direction/ajouter-demande"),Map.entry("detail-demande","/direction/detail-demande"),Map.entry("validation-offres","/direction/validation-offres"),Map.entry("detail-validation-offre","/direction/detail-validation-offre"),Map.entry("bons-commande","/direction/bons-commande"),Map.entry("detail-bc","/direction/detail-bc"),Map.entry("bons-reception","/direction/bons-reception"),Map.entry("factures","/direction/factures"),Map.entry("detail-facture","/direction/detail-facture"),Map.entry("paiements","/direction/paiements"),Map.entry("detail-paiement","/direction/detail-paiement")))
    );
}
