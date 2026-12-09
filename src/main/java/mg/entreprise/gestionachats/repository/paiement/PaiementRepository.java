package mg.entreprise.gestionachats.repository.paiement;

import mg.entreprise.gestionachats.entity.paiement.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    java.util.Optional<Paiement> findByCode(String code);
}
