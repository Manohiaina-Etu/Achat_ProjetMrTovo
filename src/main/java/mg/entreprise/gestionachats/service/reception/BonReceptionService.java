package mg.entreprise.gestionachats.service.reception;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface BonReceptionService {
    String creer(String login,mg.entreprise.gestionachats.dto.reception.BonReceptionForm formulaire);
}
