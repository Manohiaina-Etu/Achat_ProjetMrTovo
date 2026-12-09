package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.Article;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ArticleRepository extends JpaRepository<Article, Long> {
    java.util.Optional<Article> findByCode(String code);
}
