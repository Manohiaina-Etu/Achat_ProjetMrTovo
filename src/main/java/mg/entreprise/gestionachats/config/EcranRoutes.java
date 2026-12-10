package mg.entreprise.gestionachats.config;

import java.util.Map;

/** Routes des écrans actuellement disponibles par rôle. */
public final class EcranRoutes {
    private EcranRoutes() {}

    public static final Map<String, Map<String, String>> PAR_ROLE = Map.ofEntries(
        Map.entry("DEMANDEUR", Map.of(
            "demandes", "/demandes",
            "ajouter-demande", "/demandes/nouvelle",
            "detail-demande", "/demandes/detail"
        )),
        Map.entry("SERVICE_ACHAT", Map.of(
            "demandes", "/achats/demandes",
            "detail-achat", "/achats/demandes/detail",
            "consulter-fournisseur", "/achats/fournisseurs",
            "bons-commande", "/achats/bons-commande",
            "creer-bc", "/achats/bons-commande/nouveau",
            "detail-bc", "/achats/bons-commande/detail",
            "bons-livraison", "/achats/bons-livraison"
        )),
        Map.entry("FINANCE", Map.of(
            "validation-demandes", "/finance/validation-demandes",
            "validation-offres", "/finance/validation-offres",
            "validations-comptables", "/finance/validations-comptables"
        )),
        Map.entry("COMPTABLE", Map.of(
            "validation-demandes", "/comptable/validation-demandes",
            "validation-offres", "/comptable/validation-offres",
            "factures", "/comptable/factures",
            "ajouter-facture", "/comptable/factures/nouvelle",
            "ajouter-avoir", "/comptable/avoirs/nouveau",
            "paiements", "/comptable/paiements",
            "ajouter-paiement", "/comptable/paiements/nouveau"
        )),
        Map.entry("MAGASIN", Map.of(
            "bons-reception", "/magasin/bons-reception",
            "creer-bon-reception", "/magasin/creer-bon-reception",
            "bons-retour", "/magasin/bons-retour",
            "ajouter-bon-retour", "/magasin/ajouter-bon-retour",
            "detail-bon-retour", "/magasin/detail-bon-retour"
        )),
        Map.entry("DIRECTION", Map.ofEntries(
            Map.entry("demandes", "/direction/demandes"),
            Map.entry("ajouter-demande", "/direction/ajouter-demande"),
            Map.entry("detail-demande", "/direction/detail-demande"),
            Map.entry("validation-offres", "/direction/validation-offres"),
            Map.entry("detail-validation-offre", "/direction/detail-validation-offre"),
            Map.entry("bons-commande", "/direction/bons-commande"),
            Map.entry("detail-bc", "/direction/detail-bc"),
            Map.entry("bons-reception", "/direction/bons-reception"),
            Map.entry("factures", "/direction/factures"),
            Map.entry("detail-facture", "/direction/detail-facture"),
            Map.entry("paiements", "/direction/paiements"),
            Map.entry("detail-paiement", "/direction/detail-paiement")
        ))
    );
}
