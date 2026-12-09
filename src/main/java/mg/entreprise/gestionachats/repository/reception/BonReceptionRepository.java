package mg.entreprise.gestionachats.repository.reception;

import mg.entreprise.gestionachats.entity.reception.BonReception;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BonReceptionRepository extends JpaRepository<BonReception, Long> {
    java.util.Optional<BonReception> findByCode(String code);
}
