package mg.entreprise.gestionachats;

import mg.entreprise.gestionachats.config.IntegrationConfig;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IntegrationConfigTests {
    @Test void aucunContratAbsentNeSimuleUneApprobation() {
        var config=new IntegrationConfig();
        assertThrows(BusinessRuleException.class,()->config.validationMontantPort().estFavorable(1L));
        assertThrows(BusinessRuleException.class,()->config.validationMontantPort().soumettre(1L,1L,BigDecimal.ZERO,BigDecimal.TEN,""));
        assertThrows(BusinessRuleException.class,()->config.offreApprouveePort().consulter(1L));
    }
    @Test void aucuneDonneeDeStockOuBudgetInventee() {
        var config=new IntegrationConfig();
        assertThrows(BusinessRuleException.class,()->config.consultationStockPort().disponible(1L));
        assertThrows(BusinessRuleException.class,()->config.consultationBudgetPort().consulter(1L));
    }
}
