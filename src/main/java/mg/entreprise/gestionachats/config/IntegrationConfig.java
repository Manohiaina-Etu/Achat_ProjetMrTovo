package mg.entreprise.gestionachats.config;

import mg.entreprise.gestionachats.service.integration.*;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import org.springframework.context.annotation.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
@Configuration
public class IntegrationConfig {
    @Bean @ConditionalOnMissingBean(ValidationMontantPort.class)
    public ValidationMontantPort validationMontantPort() {
        return new ValidationMontantPort() {
            public void soumettre(Long d,Long u,java.math.BigDecimal min,java.math.BigDecimal max,String c) { throw new BusinessRuleException("Transmission indisponible : le service de validation du montant Dev 2 doit être connecté."); }
            public boolean estFavorable(Long d) { throw new BusinessRuleException("Validation du montant indisponible : connecter le contrat Dev 2."); }
        };
    }
    @Bean @ConditionalOnMissingBean(ConsultationStockPort.class)
    public ConsultationStockPort consultationStockPort() { return id -> { throw new BusinessRuleException("Consultation du stock indisponible : connecter le contrat Dev 3."); }; }
    @Bean @ConditionalOnMissingBean(ConsultationBudgetPort.class)
    public ConsultationBudgetPort consultationBudgetPort() { return id -> { throw new BusinessRuleException("Consultation budgétaire indisponible : connecter le contrat Dev 2."); }; }
    @Bean @ConditionalOnMissingBean(OffreApprouveePort.class)
    public OffreApprouveePort offreApprouveePort() { return id -> { throw new BusinessRuleException("Offre approuvée indisponible : connecter les contrats de choix Dev 2 et de décision Dev 3."); }; }
}
