package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.Magasin;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MagasinRepository extends JpaRepository<Magasin, Long> {
    java.util.Optional<Magasin> findByCode(String code);
}
