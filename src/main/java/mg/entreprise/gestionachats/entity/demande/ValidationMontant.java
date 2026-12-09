package mg.entreprise.gestionachats.entity.demande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.demande.DemandeAchat;
import mg.entreprise.gestionachats.entity.referentiel.CircuitValidationMontant;
import mg.entreprise.gestionachats.entity.referentiel.Role;
import mg.entreprise.gestionachats.entity.referentiel.StatutDemande;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "validations_montant", schema = "achats")
public class ValidationMontant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "demande_id", nullable = false)
    private Long demandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false)
    private DemandeAchat demande;
    @Column(name = "numero_tentative", nullable = false)
    private Short numeroTentative;
    @Column(name = "circuit_id", nullable = false)
    private Long circuitId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "circuit_id", insertable = false, updatable = false)
    private CircuitValidationMontant circuit;
    @Column(name = "role_validateur_id", nullable = false)
    private Long roleValidateurId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_validateur_id", insertable = false, updatable = false)
    private Role roleValidateur;
    @Column(name = "statut_id", nullable = false)
    private Long statutId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "statut_id", insertable = false, updatable = false)
    private StatutDemande statut;
    @Column(name = "montant_min", nullable = false, precision = 16, scale = 2)
    private BigDecimal montantMin;
    @Column(name = "montant_max", nullable = false, precision = 16, scale = 2)
    private BigDecimal montantMax;
    @Column(name = "assigne_le", nullable = false)
    private OffsetDateTime assigneLe = OffsetDateTime.now();
    @Column(name = "valide_par_id", nullable = true)
    private Long valideParId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "valide_par_id", insertable = false, updatable = false)
    private Utilisateur validePar;
    @Column(name = "date_decision", nullable = true)
    private OffsetDateTime dateDecision;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getDemandeId() { return demandeId; }
    public void setDemandeId(Long value) { this.demandeId = value; }
    public DemandeAchat getDemande() { return demande; }
    public Short getNumeroTentative() { return numeroTentative; }
    public void setNumeroTentative(Short value) { this.numeroTentative = value; }
    public Long getCircuitId() { return circuitId; }
    public void setCircuitId(Long value) { this.circuitId = value; }
    public CircuitValidationMontant getCircuit() { return circuit; }
    public Long getRoleValidateurId() { return roleValidateurId; }
    public void setRoleValidateurId(Long value) { this.roleValidateurId = value; }
    public Role getRoleValidateur() { return roleValidateur; }
    public Long getStatutId() { return statutId; }
    public void setStatutId(Long value) { this.statutId = value; }
    public StatutDemande getStatut() { return statut; }
    public BigDecimal getMontantMin() { return montantMin; }
    public void setMontantMin(BigDecimal value) { this.montantMin = value; }
    public BigDecimal getMontantMax() { return montantMax; }
    public void setMontantMax(BigDecimal value) { this.montantMax = value; }
    public OffsetDateTime getAssigneLe() { return assigneLe; }
    public void setAssigneLe(OffsetDateTime value) { this.assigneLe = value; }
    public Long getValideParId() { return valideParId; }
    public void setValideParId(Long value) { this.valideParId = value; }
    public Utilisateur getValidePar() { return validePar; }
    public OffsetDateTime getDateDecision() { return dateDecision; }
    public void setDateDecision(OffsetDateTime value) { this.dateDecision = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
