package mg.entreprise.gestionachats.repository.facture;

import mg.entreprise.gestionachats.entity.facture.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FactureRepository extends JpaRepository<Facture, Long> {
    java.util.Optional<Facture> findByCode(String code);
}
