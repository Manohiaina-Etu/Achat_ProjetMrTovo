package mg.entreprise.gestionachats.repository.demande;

import mg.entreprise.gestionachats.entity.demande.ValidationMontant;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ValidationMontantRepository extends JpaRepository<ValidationMontant, Long> {
}
