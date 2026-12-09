package mg.entreprise.gestionachats.entity.reception;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.commande.BonCommande;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "bons_reception", schema = "achats")
public class BonReception {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "bon_commande_id", nullable = false)
    private Long bonCommandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_commande_id", insertable = false, updatable = false)
    private BonCommande bonCommande;
    @Column(name = "date_reception", nullable = false)
    private LocalDate dateReception;
    @Column(name = "remarque", nullable = false, columnDefinition = "text")
    private String remarque = "";
    @Column(name = "cree_par_id", nullable = false)
    private Long creeParId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cree_par_id", insertable = false, updatable = false)
    private Utilisateur creePar;
    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public Long getBonCommandeId() { return bonCommandeId; }
    public void setBonCommandeId(Long value) { this.bonCommandeId = value; }
    public BonCommande getBonCommande() { return bonCommande; }
    public LocalDate getDateReception() { return dateReception; }
    public void setDateReception(LocalDate value) { this.dateReception = value; }
    public String getRemarque() { return remarque; }
    public void setRemarque(String value) { this.remarque = value; }
    public Long getCreeParId() { return creeParId; }
    public void setCreeParId(Long value) { this.creeParId = value; }
    public Utilisateur getCreePar() { return creePar; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime value) { this.creeLe = value; }
}
