package mg.entreprise.gestionachats.service.paiement;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface PaiementService {
    String creer(String login,mg.entreprise.gestionachats.dto.paiement.PaiementForm formulaire);
}
