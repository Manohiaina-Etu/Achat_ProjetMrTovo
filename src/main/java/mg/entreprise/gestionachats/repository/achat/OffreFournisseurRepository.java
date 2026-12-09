package mg.entreprise.gestionachats.repository.achat;

import mg.entreprise.gestionachats.entity.achat.OffreFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OffreFournisseurRepository extends JpaRepository<OffreFournisseur, Long> {
    java.util.Optional<OffreFournisseur> findByCode(String code);
}
