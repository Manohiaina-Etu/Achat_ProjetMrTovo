package mg.entreprise.gestionachats.service.achat;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface AchatService {
    void transmettre(String code,String login,String commentaire);
}
