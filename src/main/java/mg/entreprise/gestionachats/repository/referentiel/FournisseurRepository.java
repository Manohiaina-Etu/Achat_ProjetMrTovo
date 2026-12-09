package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {
    java.util.Optional<Fournisseur> findByCode(String code);
}
