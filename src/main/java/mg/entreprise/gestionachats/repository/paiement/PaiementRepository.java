package mg.entreprise.gestionachats.repository.paiement;

import org.springframework.data.jpa.repository.JpaRepository;

import mg.entreprise.gestionachats.entity.paiement.Paiement;

import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByFactureIdOrderByDatePaiementDesc(Long factureId);
}
