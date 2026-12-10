package mg.entreprise.gestionachats.repository.facture;

import org.springframework.data.jpa.repository.JpaRepository;

import mg.entreprise.gestionachats.entity.facture.Avoir;

import java.util.List;

public interface AvoirRepository extends JpaRepository<Avoir, Long> {
    List<Avoir> findByFactureIdOrderByDateAvoirDesc(Long factureId);
}
