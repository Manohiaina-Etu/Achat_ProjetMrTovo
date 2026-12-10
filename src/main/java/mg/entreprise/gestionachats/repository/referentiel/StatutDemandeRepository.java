package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.StatutDemande;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StatutDemandeRepository extends JpaRepository<StatutDemande, Long> {
    java.util.Optional<StatutDemande> findByCode(String code);
}
