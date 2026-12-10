package mg.entreprise.gestionachats.repository;

import mg.entreprise.gestionachats.entity.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByFactureIdOrderByDatePaiementDesc(Long factureId);
}
