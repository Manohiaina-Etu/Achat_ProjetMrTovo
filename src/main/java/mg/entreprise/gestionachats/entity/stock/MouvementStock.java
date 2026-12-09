package mg.entreprise.gestionachats.entity.stock;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.reception.BonReceptionLigne;
import mg.entreprise.gestionachats.entity.reception.BonRetourLigne;
import mg.entreprise.gestionachats.entity.referentiel.Article;
import mg.entreprise.gestionachats.entity.referentiel.Magasin;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "mouvements_stock", schema = "achats")
public class MouvementStock {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "magasin_id", nullable = false)
    private Long magasinId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "magasin_id", insertable = false, updatable = false)
    private Magasin magasin;
    @Column(name = "article_id", nullable = false)
    private Long articleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", insertable = false, updatable = false)
    private Article article;
    @Column(name = "ligne_reception_id", nullable = true)
    private Long ligneReceptionId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ligne_reception_id", insertable = false, updatable = false)
    private BonReceptionLigne ligneReception;
    @Column(name = "ligne_retour_id", nullable = true)
    private Long ligneRetourId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ligne_retour_id", insertable = false, updatable = false)
    private BonRetourLigne ligneRetour;
    @Column(name = "type_mouvement", nullable = false, length = 20)
    private String typeMouvement;
    @Column(name = "variation", nullable = false, precision = 14, scale = 3)
    private BigDecimal variation;
    @Column(name = "date_mouvement", nullable = false)
    private OffsetDateTime dateMouvement = OffsetDateTime.now();
    @Column(name = "utilisateur_id", nullable = false)
    private Long utilisateurId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", insertable = false, updatable = false)
    private Utilisateur utilisateur;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getMagasinId() { return magasinId; }
    public void setMagasinId(Long value) { this.magasinId = value; }
    public Magasin getMagasin() { return magasin; }
    public Long getArticleId() { return articleId; }
    public void setArticleId(Long value) { this.articleId = value; }
    public Article getArticle() { return article; }
    public Long getLigneReceptionId() { return ligneReceptionId; }
    public void setLigneReceptionId(Long value) { this.ligneReceptionId = value; }
    public BonReceptionLigne getLigneReception() { return ligneReception; }
    public Long getLigneRetourId() { return ligneRetourId; }
    public void setLigneRetourId(Long value) { this.ligneRetourId = value; }
    public BonRetourLigne getLigneRetour() { return ligneRetour; }
    public String getTypeMouvement() { return typeMouvement; }
    public void setTypeMouvement(String value) { this.typeMouvement = value; }
    public BigDecimal getVariation() { return variation; }
    public void setVariation(BigDecimal value) { this.variation = value; }
    public OffsetDateTime getDateMouvement() { return dateMouvement; }
    public void setDateMouvement(OffsetDateTime value) { this.dateMouvement = value; }
    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long value) { this.utilisateurId = value; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
