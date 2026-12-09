package mg.entreprise.gestionachats.service.direction;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface DecisionDirectionService {
    void decider(String login,mg.entreprise.gestionachats.dto.direction.DecisionDirectionForm formulaire);
}
