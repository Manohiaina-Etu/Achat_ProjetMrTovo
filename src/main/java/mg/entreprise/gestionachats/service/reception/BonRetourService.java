package mg.entreprise.gestionachats.service.reception;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface BonRetourService {
    String creer(String login,mg.entreprise.gestionachats.dto.reception.BonRetourForm formulaire);
}
