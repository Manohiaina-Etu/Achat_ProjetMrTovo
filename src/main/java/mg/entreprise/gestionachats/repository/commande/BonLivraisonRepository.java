package mg.entreprise.gestionachats.repository.commande;

import mg.entreprise.gestionachats.entity.commande.BonLivraison;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BonLivraisonRepository extends JpaRepository<BonLivraison, Long> {
    java.util.Optional<BonLivraison> findByCode(String code);
}
