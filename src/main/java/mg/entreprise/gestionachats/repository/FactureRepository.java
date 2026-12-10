package mg.entreprise.gestionachats.repository;

import mg.entreprise.gestionachats.entity.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FactureRepository extends JpaRepository<Facture, Long> {
    Optional<Facture> findByCode(String code);
}
