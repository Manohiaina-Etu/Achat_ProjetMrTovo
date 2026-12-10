package mg.entreprise.gestionachats.repository;

import mg.entreprise.gestionachats.entity.Avoir;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AvoirRepository extends JpaRepository<Avoir, Long> {
    List<Avoir> findByFactureIdOrderByDateAvoirDesc(Long factureId);
}
