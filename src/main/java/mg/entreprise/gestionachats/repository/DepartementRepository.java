package mg.entreprise.gestionachats.repository;

import mg.entreprise.gestionachats.entity.Departement;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DepartementRepository extends JpaRepository<Departement, Long> {
    java.util.Optional<Departement> findByCode(String code);
}
