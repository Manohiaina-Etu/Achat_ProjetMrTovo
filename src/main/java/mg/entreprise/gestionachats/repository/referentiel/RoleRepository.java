package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.Role;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RoleRepository extends JpaRepository<Role, Long> {
    java.util.Optional<Role> findByCode(String code);
}
