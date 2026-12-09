package mg.entreprise.gestionachats.repository.stock;

import mg.entreprise.gestionachats.entity.stock.MouvementStock;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {
}
