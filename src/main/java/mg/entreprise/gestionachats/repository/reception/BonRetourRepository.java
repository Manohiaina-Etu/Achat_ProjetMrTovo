package mg.entreprise.gestionachats.repository.reception;

import mg.entreprise.gestionachats.entity.reception.BonRetour;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BonRetourRepository extends JpaRepository<BonRetour, Long> {
    java.util.Optional<BonRetour> findByCode(String code);
}
