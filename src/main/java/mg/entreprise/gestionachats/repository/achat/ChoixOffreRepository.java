package mg.entreprise.gestionachats.repository.achat;

import mg.entreprise.gestionachats.entity.achat.ChoixOffre;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ChoixOffreRepository extends JpaRepository<ChoixOffre, Long> {
}
