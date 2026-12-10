package mg.entreprise.gestionachats.service.demande;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface DemandeWorkflowService {
    void enregistrer(Long demandeId,String evenement,String etatCode,String statutCode,Long acteurId,String commentaire);
}
