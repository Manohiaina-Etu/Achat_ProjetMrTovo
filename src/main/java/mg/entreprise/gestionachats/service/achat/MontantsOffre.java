package mg.entreprise.gestionachats.service.achat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;

/** Même arrondi global que v_offres_fournisseur_totaux, sans arrondi intermédiaire. */
public record MontantsOffre(BigDecimal ht, BigDecimal tva, BigDecimal ttc) {
    public record Ligne(BigDecimal quantite, BigDecimal prixHt, BigDecimal tauxTva) {}

    public static MontantsOffre calculer(Collection<Ligne> lignes) {
        BigDecimal ht = BigDecimal.ZERO;
        BigDecimal tva = BigDecimal.ZERO;
        for (Ligne ligne : lignes) {
            BigDecimal montant = ligne.quantite().multiply(ligne.prixHt());
            ht = ht.add(montant);
            tva = tva.add(montant.multiply(ligne.tauxTva()).movePointLeft(2));
        }
        return new MontantsOffre(verifier(ht), verifier(tva), verifier(ht.add(tva)));
    }

    private static BigDecimal verifier(BigDecimal montant) {
        BigDecimal arrondi = montant.setScale(2, RoundingMode.HALF_UP);
        if (arrondi.precision() - arrondi.scale() > 14) {
            throw new BusinessRuleException("Montant trop élevé pour la précision monétaire du schéma SQL.");
        }
        return arrondi;
    }
}
