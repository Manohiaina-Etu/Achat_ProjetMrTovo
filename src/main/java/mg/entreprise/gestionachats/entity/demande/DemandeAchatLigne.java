package mg.entreprise.gestionachats.entity.demande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.demande.DemandeAchat;
import mg.entreprise.gestionachats.entity.referentiel.Article;
import mg.entreprise.gestionachats.entity.referentiel.CentreDeCout;

@Entity
@DynamicInsert
@Table(name = "demandes_achat_lignes", schema = "achats")
public class DemandeAchatLigne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "demande_id", nullable = false)
    private Long demandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false)
    private DemandeAchat demande;
    @Column(name = "numero_ligne", nullable = false)
    private Short numeroLigne;
    @Column(name = "article_id", nullable = false)
    private Long articleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", insertable = false, updatable = false)
    private Article article;
    @Column(name = "quantite", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantite;
    @Column(name = "designation", nullable = false, columnDefinition = "text")
    private String designation = "";
    @Column(name = "centre_cout_id", nullable = true)
    private Long centreCoutId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_cout_id", insertable = false, updatable = false)
    private CentreDeCout centreCout;
    @Column(name = "statut_stock", nullable = false, length = 20)
    private String statutStock;
    @Column(name = "pu_min_estime", nullable = true, precision = 16, scale = 2)
    private BigDecimal puMinEstime;
    @Column(name = "pu_max_estime", nullable = true, precision = 16, scale = 2)
    private BigDecimal puMaxEstime;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getDemandeId() { return demandeId; }
    public void setDemandeId(Long value) { this.demandeId = value; }
    public DemandeAchat getDemande() { return demande; }
    public Short getNumeroLigne() { return numeroLigne; }
    public void setNumeroLigne(Short value) { this.numeroLigne = value; }
    public Long getArticleId() { return articleId; }
    public void setArticleId(Long value) { this.articleId = value; }
    public Article getArticle() { return article; }
    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal value) { this.quantite = value; }
    public String getDesignation() { return designation; }
    public void setDesignation(String value) { this.designation = value; }
    public Long getCentreCoutId() { return centreCoutId; }
    public void setCentreCoutId(Long value) { this.centreCoutId = value; }
    public CentreDeCout getCentreCout() { return centreCout; }
    public String getStatutStock() { return statutStock; }
    public void setStatutStock(String value) { this.statutStock = value; }
    public BigDecimal getPuMinEstime() { return puMinEstime; }
    public void setPuMinEstime(BigDecimal value) { this.puMinEstime = value; }
    public BigDecimal getPuMaxEstime() { return puMaxEstime; }
    public void setPuMaxEstime(BigDecimal value) { this.puMaxEstime = value; }
}
