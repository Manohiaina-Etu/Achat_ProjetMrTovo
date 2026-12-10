package mg.entreprise.gestionachats.entity.demande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.demande.DemandeAchatLigne;
import mg.entreprise.gestionachats.entity.referentiel.CentreDeCout;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "affectations_centre_cout", schema = "achats")
public class AffectationCentreCout {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "demande_ligne_id", nullable = false)
    private Long demandeLigneId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_ligne_id", insertable = false, updatable = false)
    private DemandeAchatLigne demandeLigne;
    @Column(name = "centre_cout_id", nullable = false)
    private Long centreCoutId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_cout_id", insertable = false, updatable = false)
    private CentreDeCout centreCout;
    @Column(name = "montant_a_affecter", nullable = false, precision = 16, scale = 2)
    private BigDecimal montantAAffecter = BigDecimal.ZERO;
    @Column(name = "budget_avant", nullable = true, precision = 16, scale = 2)
    private BigDecimal budgetAvant;
    @Column(name = "budget_a_relever", nullable = false, precision = 16, scale = 2)
    private BigDecimal budgetARelever = BigDecimal.ZERO;
    @Column(name = "affecte_par_id", nullable = false)
    private Long affecteParId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "affecte_par_id", insertable = false, updatable = false)
    private Utilisateur affectePar;
    @Column(name = "affecte_le", nullable = false)
    private OffsetDateTime affecteLe = OffsetDateTime.now();
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getDemandeLigneId() { return demandeLigneId; }
    public void setDemandeLigneId(Long value) { this.demandeLigneId = value; }
    public DemandeAchatLigne getDemandeLigne() { return demandeLigne; }
    public Long getCentreCoutId() { return centreCoutId; }
    public void setCentreCoutId(Long value) { this.centreCoutId = value; }
    public CentreDeCout getCentreCout() { return centreCout; }
    public BigDecimal getMontantAAffecter() { return montantAAffecter; }
    public void setMontantAAffecter(BigDecimal value) { this.montantAAffecter = value; }
    public BigDecimal getBudgetAvant() { return budgetAvant; }
    public void setBudgetAvant(BigDecimal value) { this.budgetAvant = value; }
    public BigDecimal getBudgetARelever() { return budgetARelever; }
    public void setBudgetARelever(BigDecimal value) { this.budgetARelever = value; }
    public Long getAffecteParId() { return affecteParId; }
    public void setAffecteParId(Long value) { this.affecteParId = value; }
    public Utilisateur getAffectePar() { return affectePar; }
    public OffsetDateTime getAffecteLe() { return affecteLe; }
    public void setAffecteLe(OffsetDateTime value) { this.affecteLe = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
