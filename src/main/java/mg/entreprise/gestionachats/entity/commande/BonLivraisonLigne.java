package mg.entreprise.gestionachats.entity.commande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.commande.BonCommandeLigne;
import mg.entreprise.gestionachats.entity.commande.BonLivraison;

@Entity
@DynamicInsert
@Table(name = "bons_livraison_lignes", schema = "achats")
public class BonLivraisonLigne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "bon_livraison_id", nullable = false)
    private Long bonLivraisonId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_livraison_id", insertable = false, updatable = false)
    private BonLivraison bonLivraison;
    @Column(name = "bon_commande_ligne_id", nullable = false)
    private Long bonCommandeLigneId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_commande_ligne_id", insertable = false, updatable = false)
    private BonCommandeLigne bonCommandeLigne;
    @Column(name = "quantite_annoncee", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteAnnoncee;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getBonLivraisonId() { return bonLivraisonId; }
    public void setBonLivraisonId(Long value) { this.bonLivraisonId = value; }
    public BonLivraison getBonLivraison() { return bonLivraison; }
    public Long getBonCommandeLigneId() { return bonCommandeLigneId; }
    public void setBonCommandeLigneId(Long value) { this.bonCommandeLigneId = value; }
    public BonCommandeLigne getBonCommandeLigne() { return bonCommandeLigne; }
    public BigDecimal getQuantiteAnnoncee() { return quantiteAnnoncee; }
    public void setQuantiteAnnoncee(BigDecimal value) { this.quantiteAnnoncee = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
