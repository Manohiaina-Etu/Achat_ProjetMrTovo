package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.CategorieArticle;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategorieArticleRepository extends JpaRepository<CategorieArticle, Long> {
    java.util.Optional<CategorieArticle> findByCode(String code);
}
