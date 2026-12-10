package mg.entreprise.gestionachats.repository.facture;

import org.springframework.data.jpa.repository.JpaRepository;

import mg.entreprise.gestionachats.entity.facture.Facture;

import java.util.Optional;

public interface FactureRepository extends JpaRepository<Facture, Long> {
    Optional<Facture> findByCode(String code);
}
