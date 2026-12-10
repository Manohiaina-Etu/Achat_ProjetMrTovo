package mg.entreprise.gestionachats.entity.achat;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.achat.OffreFournisseur;
import mg.entreprise.gestionachats.entity.demande.DemandeAchatLigne;

@Entity
@DynamicInsert
@Table(name = "offres_fournisseur_lignes", schema = "achats")
public class OffreFournisseurLigne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "offre_id", nullable = false)
    private Long offreId;
    @Column(name = "demande_id", nullable = false)
    private Long demandeId;
    @Column(name = "demande_ligne_id", nullable = false)
    private Long demandeLigneId;
    @Column(name = "prix_unitaire_ht", nullable = false, precision = 16, scale = 2)
    private BigDecimal prixUnitaireHt;
    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 2)
    private BigDecimal tauxTva = BigDecimal.ZERO;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({@JoinColumn(name = "offre_id", referencedColumnName = "id", insertable = false, updatable = false), @JoinColumn(name = "demande_id", referencedColumnName = "demande_id", insertable = false, updatable = false)})
    private OffreFournisseur offre;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({@JoinColumn(name = "demande_ligne_id", referencedColumnName = "id", insertable = false, updatable = false), @JoinColumn(name = "demande_id", referencedColumnName = "demande_id", insertable = false, updatable = false)})
    private DemandeAchatLigne demandeLigne;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getOffreId() { return offreId; }
    public void setOffreId(Long value) { this.offreId = value; }
    public Long getDemandeId() { return demandeId; }
    public void setDemandeId(Long value) { this.demandeId = value; }
    public Long getDemandeLigneId() { return demandeLigneId; }
    public void setDemandeLigneId(Long value) { this.demandeLigneId = value; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal value) { this.prixUnitaireHt = value; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal value) { this.tauxTva = value; }
    public OffreFournisseur getOffre() { return offre; }
    public DemandeAchatLigne getDemandeLigne() { return demandeLigne; }
}
