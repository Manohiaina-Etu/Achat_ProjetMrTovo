package mg.entreprise.gestionachats.service.validation;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface ValidationMontantService {
    void decider(String login,mg.entreprise.gestionachats.dto.validation.DecisionMontantForm formulaire);
}
