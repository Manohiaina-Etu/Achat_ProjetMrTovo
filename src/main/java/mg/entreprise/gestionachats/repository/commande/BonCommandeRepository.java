package mg.entreprise.gestionachats.repository.commande;

import mg.entreprise.gestionachats.entity.commande.BonCommande;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BonCommandeRepository extends JpaRepository<BonCommande, Long> {
    java.util.Optional<BonCommande> findByCode(String code);
}
