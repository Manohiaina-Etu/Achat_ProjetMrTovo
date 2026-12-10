package mg.entreprise.gestionachats.repository.facture;

import mg.entreprise.gestionachats.entity.facture.Avoir;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AvoirRepository extends JpaRepository<Avoir, Long> {
    java.util.Optional<Avoir> findByCode(String code);
}
