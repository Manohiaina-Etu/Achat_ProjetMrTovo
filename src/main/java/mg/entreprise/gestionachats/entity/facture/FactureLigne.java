package mg.entreprise.gestionachats.entity.facture;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.facture.Facture;
import mg.entreprise.gestionachats.entity.reception.BonReceptionLigne;
import mg.entreprise.gestionachats.entity.referentiel.Article;

@Entity
@DynamicInsert
@Table(name = "facture_lignes", schema = "achats")
public class FactureLigne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "facture_id", nullable = false)
    private Long factureId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id", insertable = false, updatable = false)
    private Facture facture;
    @Column(name = "bon_reception_ligne_id", nullable = false)
    private Long bonReceptionLigneId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_reception_ligne_id", insertable = false, updatable = false)
    private BonReceptionLigne bonReceptionLigne;
    @Column(name = "article_id", nullable = false)
    private Long articleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", insertable = false, updatable = false)
    private Article article;
    @Column(name = "quantite", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantite;
    @Column(name = "prix_unitaire_ht", nullable = false, precision = 16, scale = 2)
    private BigDecimal prixUnitaireHt;
    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getFactureId() { return factureId; }
    public void setFactureId(Long value) { this.factureId = value; }
    public Facture getFacture() { return facture; }
    public Long getBonReceptionLigneId() { return bonReceptionLigneId; }
    public void setBonReceptionLigneId(Long value) { this.bonReceptionLigneId = value; }
    public BonReceptionLigne getBonReceptionLigne() { return bonReceptionLigne; }
    public Long getArticleId() { return articleId; }
    public void setArticleId(Long value) { this.articleId = value; }
    public Article getArticle() { return article; }
    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal value) { this.quantite = value; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal value) { this.prixUnitaireHt = value; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal value) { this.tauxTva = value; }
}
