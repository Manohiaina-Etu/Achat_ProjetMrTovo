package mg.entreprise.gestionachats.service.demande;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface DemandeService {
    String creer(String login, mg.entreprise.gestionachats.dto.demande.DemandeForm formulaire);
}
