package mg.entreprise.gestionachats.service.achat;

/** Contrat commun à implémenter sur la branche du module propriétaire. */
public interface OffreFournisseurService {
    String enregistrer(String code,String login,mg.entreprise.gestionachats.dto.achat.OffreForm formulaire);
}
