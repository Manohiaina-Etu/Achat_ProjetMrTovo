package mg.entreprise.gestionachats.service.integration;

import java.util.Optional;
public interface OffreApprouveePort {
    record Approbation(Long choixId, Long offreId) {}
    Optional<Approbation> consulter(Long demandeId);
}
