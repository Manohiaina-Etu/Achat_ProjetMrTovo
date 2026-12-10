package mg.entreprise.gestionachats.service.notification;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface NotificationService {
    java.util.List<java.util.Map<String,Object>> consulter(String login);
}
