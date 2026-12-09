package mg.entreprise.gestionachats.entity.reception;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.commande.BonCommandeLigne;
import mg.entreprise.gestionachats.entity.reception.BonReception;

@Entity
@DynamicInsert
@Table(name = "bons_reception_lignes", schema = "achats")
public class BonReceptionLigne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "bon_reception_id", nullable = false)
    private Long bonReceptionId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_reception_id", insertable = false, updatable = false)
    private BonReception bonReception;
    @Column(name = "bon_commande_ligne_id", nullable = false)
    private Long bonCommandeLigneId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_commande_ligne_id", insertable = false, updatable = false)
    private BonCommandeLigne bonCommandeLigne;
    @Column(name = "quantite_recue", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteRecue;
    @Column(name = "quantite_acceptee", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteAcceptee = BigDecimal.ZERO;
    @Column(name = "quantite_refusee", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteRefusee = BigDecimal.ZERO;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getBonReceptionId() { return bonReceptionId; }
    public void setBonReceptionId(Long value) { this.bonReceptionId = value; }
    public BonReception getBonReception() { return bonReception; }
    public Long getBonCommandeLigneId() { return bonCommandeLigneId; }
    public void setBonCommandeLigneId(Long value) { this.bonCommandeLigneId = value; }
    public BonCommandeLigne getBonCommandeLigne() { return bonCommandeLigne; }
    public BigDecimal getQuantiteRecue() { return quantiteRecue; }
    public void setQuantiteRecue(BigDecimal value) { this.quantiteRecue = value; }
    public BigDecimal getQuantiteAcceptee() { return quantiteAcceptee; }
    public void setQuantiteAcceptee(BigDecimal value) { this.quantiteAcceptee = value; }
    public BigDecimal getQuantiteRefusee() { return quantiteRefusee; }
    public void setQuantiteRefusee(BigDecimal value) { this.quantiteRefusee = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
