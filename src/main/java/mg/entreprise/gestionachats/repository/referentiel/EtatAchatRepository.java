package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.EtatAchat;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EtatAchatRepository extends JpaRepository<EtatAchat, Long> {
    java.util.Optional<EtatAchat> findByCode(String code);
}
