package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.Departement;

@Entity
@DynamicInsert
@Table(name = "centres_de_cout", schema = "achats")
public class CentreDeCout {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "libelle", nullable = false, length = 150)
    private String libelle;
    @Column(name = "departement_id", nullable = false)
    private Long departementId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departement_id", insertable = false, updatable = false)
    private Departement departement;
    @Column(name = "exercice", nullable = false)
    private Short exercice;
    @Column(name = "budget_alloue", nullable = false, precision = 16, scale = 2)
    private BigDecimal budgetAlloue = BigDecimal.ZERO;
    @Column(name = "budget_consomme", nullable = false, precision = 16, scale = 2)
    private BigDecimal budgetConsomme = BigDecimal.ZERO;
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String value) { this.libelle = value; }
    public Long getDepartementId() { return departementId; }
    public void setDepartementId(Long value) { this.departementId = value; }
    public Departement getDepartement() { return departement; }
    public Short getExercice() { return exercice; }
    public void setExercice(Short value) { this.exercice = value; }
    public BigDecimal getBudgetAlloue() { return budgetAlloue; }
    public void setBudgetAlloue(BigDecimal value) { this.budgetAlloue = value; }
    public BigDecimal getBudgetConsomme() { return budgetConsomme; }
    public void setBudgetConsomme(BigDecimal value) { this.budgetConsomme = value; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean value) { this.actif = value; }
}
