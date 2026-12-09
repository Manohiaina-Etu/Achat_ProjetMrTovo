package mg.entreprise.gestionachats.repository.demande;

import mg.entreprise.gestionachats.entity.demande.DemandeAchat;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DemandeAchatRepository extends JpaRepository<DemandeAchat, Long> {
    java.util.Optional<DemandeAchat> findByCode(String code);
}
