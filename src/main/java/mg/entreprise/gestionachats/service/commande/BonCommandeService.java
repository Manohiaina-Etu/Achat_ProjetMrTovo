package mg.entreprise.gestionachats.service.commande;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface BonCommandeService {
    String creer(String codeDemande,String login);
}
