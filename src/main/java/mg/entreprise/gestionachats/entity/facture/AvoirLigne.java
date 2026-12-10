package mg.entreprise.gestionachats.entity.facture;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.facture.Avoir;
import mg.entreprise.gestionachats.entity.facture.FactureLigne;

@Entity
@DynamicInsert
@Table(name = "avoir_lignes", schema = "achats")
public class AvoirLigne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "avoir_id", nullable = false)
    private Long avoirId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avoir_id", insertable = false, updatable = false)
    private Avoir avoir;
    @Column(name = "facture_ligne_id", nullable = false)
    private Long factureLigneId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_ligne_id", insertable = false, updatable = false)
    private FactureLigne factureLigne;
    @Column(name = "quantite", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantite;
    @Column(name = "prix_unitaire_ht", nullable = false, precision = 16, scale = 2)
    private BigDecimal prixUnitaireHt;
    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getAvoirId() { return avoirId; }
    public void setAvoirId(Long value) { this.avoirId = value; }
    public Avoir getAvoir() { return avoir; }
    public Long getFactureLigneId() { return factureLigneId; }
    public void setFactureLigneId(Long value) { this.factureLigneId = value; }
    public FactureLigne getFactureLigne() { return factureLigne; }
    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal value) { this.quantite = value; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal value) { this.prixUnitaireHt = value; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal value) { this.tauxTva = value; }
}
