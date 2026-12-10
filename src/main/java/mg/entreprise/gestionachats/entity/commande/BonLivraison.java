package mg.entreprise.gestionachats.entity.commande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.commande.BonCommande;

@Entity
@DynamicInsert
@Table(name = "bons_livraison", schema = "achats")
public class BonLivraison {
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
    @Column(name = "date_prevue", nullable = true)
    private LocalDate datePrevue;
    @Column(name = "statut", nullable = false, length = 20)
    private String statut;
    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public Long getBonCommandeId() { return bonCommandeId; }
    public void setBonCommandeId(Long value) { this.bonCommandeId = value; }
    public BonCommande getBonCommande() { return bonCommande; }
    public LocalDate getDatePrevue() { return datePrevue; }
    public void setDatePrevue(LocalDate value) { this.datePrevue = value; }
    public String getStatut() { return statut; }
    public void setStatut(String value) { this.statut = value; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime value) { this.creeLe = value; }
}
