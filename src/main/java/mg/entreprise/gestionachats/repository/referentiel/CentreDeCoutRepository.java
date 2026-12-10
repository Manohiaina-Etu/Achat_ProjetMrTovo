package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.CentreDeCout;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CentreDeCoutRepository extends JpaRepository<CentreDeCout, Long> {
    java.util.Optional<CentreDeCout> findByCode(String code);
}
