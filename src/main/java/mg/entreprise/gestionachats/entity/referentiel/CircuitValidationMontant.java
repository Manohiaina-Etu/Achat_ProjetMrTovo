package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.referentiel.Role;

@Entity
@DynamicInsert
@Table(name = "circuits_validation_montant", schema = "achats")
public class CircuitValidationMontant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "role_id", nullable = false)
    private Long roleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", insertable = false, updatable = false)
    private Role role;
    @Column(name = "montant_min", nullable = false, precision = 16, scale = 2)
    private BigDecimal montantMin;
    @Column(name = "montant_max", nullable = true, precision = 16, scale = 2)
    private BigDecimal montantMax;
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getRoleId() { return roleId; }
    public void setRoleId(Long value) { this.roleId = value; }
    public Role getRole() { return role; }
    public BigDecimal getMontantMin() { return montantMin; }
    public void setMontantMin(BigDecimal value) { this.montantMin = value; }
    public BigDecimal getMontantMax() { return montantMax; }
    public void setMontantMax(BigDecimal value) { this.montantMax = value; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean value) { this.actif = value; }
}
