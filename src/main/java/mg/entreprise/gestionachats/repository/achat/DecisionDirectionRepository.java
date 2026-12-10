package mg.entreprise.gestionachats.repository.achat;

import mg.entreprise.gestionachats.entity.achat.DecisionDirection;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DecisionDirectionRepository extends JpaRepository<DecisionDirection, Long> {
}
