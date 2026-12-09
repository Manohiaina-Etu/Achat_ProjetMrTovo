package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.referentiel.Article;
import mg.entreprise.gestionachats.entity.referentiel.Magasin;

@Entity
@DynamicInsert
@Table(name = "stocks", schema = "achats")
@IdClass(Stock.Key.class)
public class Stock {
    @Id
    @Column(name = "magasin_id", nullable = false)
    private Long magasinId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "magasin_id", insertable = false, updatable = false)
    private Magasin magasin;
    @Id
    @Column(name = "article_id", nullable = false)
    private Long articleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", insertable = false, updatable = false)
    private Article article;
    @Column(name = "quantite_disponible", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteDisponible = BigDecimal.ZERO;
    @Column(name = "quantite_quarantaine", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteQuarantaine = BigDecimal.ZERO;
    @Column(name = "statut", nullable = false, length = 20)
    private String statut;
    @Column(name = "mis_a_jour_le", nullable = false)
    private OffsetDateTime misAJourLe = OffsetDateTime.now();

    public Long getMagasinId() { return magasinId; }
    public void setMagasinId(Long value) { this.magasinId = value; }
    public Magasin getMagasin() { return magasin; }
    public Long getArticleId() { return articleId; }
    public void setArticleId(Long value) { this.articleId = value; }
    public Article getArticle() { return article; }
    public BigDecimal getQuantiteDisponible() { return quantiteDisponible; }
    public void setQuantiteDisponible(BigDecimal value) { this.quantiteDisponible = value; }
    public BigDecimal getQuantiteQuarantaine() { return quantiteQuarantaine; }
    public void setQuantiteQuarantaine(BigDecimal value) { this.quantiteQuarantaine = value; }
    public String getStatut() { return statut; }
    public void setStatut(String value) { this.statut = value; }
    public OffsetDateTime getMisAJourLe() { return misAJourLe; }
    public void setMisAJourLe(OffsetDateTime value) { this.misAJourLe = value; }
    public static class Key implements java.io.Serializable {
        public Long magasinId;
        public Long articleId;
        public Key() {}
        @Override public boolean equals(Object o) { return o instanceof Key k && java.util.Objects.equals(magasinId, k.magasinId) && java.util.Objects.equals(articleId, k.articleId); }
        @Override public int hashCode() { return java.util.Objects.hash(magasinId, articleId); }
    }

}
