package mg.entreprise.gestionachats.entity.commande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.achat.OffreFournisseurLigne;
import mg.entreprise.gestionachats.entity.commande.BonCommande;
import mg.entreprise.gestionachats.entity.demande.DemandeAchatLigne;

@Entity
@DynamicInsert
@Table(name = "bons_commande_lignes", schema = "achats")
public class BonCommandeLigne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "bon_commande_id", nullable = false)
    private Long bonCommandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_commande_id", insertable = false, updatable = false)
    private BonCommande bonCommande;
    @Column(name = "demande_ligne_id", nullable = false)
    private Long demandeLigneId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_ligne_id", insertable = false, updatable = false)
    private DemandeAchatLigne demandeLigne;
    @Column(name = "offre_ligne_id", nullable = false)
    private Long offreLigneId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offre_ligne_id", insertable = false, updatable = false)
    private OffreFournisseurLigne offreLigne;
    @Column(name = "quantite", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantite;
    @Column(name = "prix_unitaire_ht", nullable = false, precision = 16, scale = 2)
    private BigDecimal prixUnitaireHt;
    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getBonCommandeId() { return bonCommandeId; }
    public void setBonCommandeId(Long value) { this.bonCommandeId = value; }
    public BonCommande getBonCommande() { return bonCommande; }
    public Long getDemandeLigneId() { return demandeLigneId; }
    public void setDemandeLigneId(Long value) { this.demandeLigneId = value; }
    public DemandeAchatLigne getDemandeLigne() { return demandeLigne; }
    public Long getOffreLigneId() { return offreLigneId; }
    public void setOffreLigneId(Long value) { this.offreLigneId = value; }
    public OffreFournisseurLigne getOffreLigne() { return offreLigne; }
    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal value) { this.quantite = value; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal value) { this.prixUnitaireHt = value; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal value) { this.tauxTva = value; }
}
