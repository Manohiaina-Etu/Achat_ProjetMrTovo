package mg.entreprise.gestionachats.service.demande;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface DemandeConsultationService {
    java.util.List<java.util.Map<String,Object>> accessibles(String login);
    java.util.Map<String,Object> detail(String code,String login);
}
