package mg.entreprise.gestionachats.service.validation;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface ValidationOffreService {
    void choisir(String login,mg.entreprise.gestionachats.dto.validation.ChoixOffreForm formulaire);
}
