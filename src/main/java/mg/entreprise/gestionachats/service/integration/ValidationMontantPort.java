package mg.entreprise.gestionachats.service.integration;

import java.math.BigDecimal;
public interface ValidationMontantPort {
    void soumettre(Long demandeId, Long acteurId, BigDecimal minimum, BigDecimal maximum, String commentaire);
    boolean estFavorable(Long demandeId);
}
