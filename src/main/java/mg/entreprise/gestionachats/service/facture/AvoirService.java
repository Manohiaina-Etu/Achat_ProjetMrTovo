package mg.entreprise.gestionachats.service.facture;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface AvoirService {
    String creer(String login,mg.entreprise.gestionachats.dto.facture.AvoirForm formulaire);
}
