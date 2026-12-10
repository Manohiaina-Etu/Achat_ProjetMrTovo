package mg.entreprise.gestionachats.entity.achat;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.demande.DemandeAchat;
import mg.entreprise.gestionachats.entity.referentiel.Fournisseur;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "offres_fournisseur", schema = "achats")
public class OffreFournisseur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "demande_id", nullable = false)
    private Long demandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false)
    private DemandeAchat demande;
    @Column(name = "fournisseur_id", nullable = false)
    private Long fournisseurId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id", insertable = false, updatable = false)
    private Fournisseur fournisseur;
    @Column(name = "delai_livraison_jours", nullable = false)
    private Short delaiLivraisonJours;
    @Column(name = "delai_paiement_jours", nullable = false)
    private Short delaiPaiementJours;
    @Column(name = "date_offre", nullable = false)
    private LocalDate dateOffre;
    @Column(name = "condition_vente", nullable = false, columnDefinition = "text")
    private String conditionVente = "";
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
    public Long getDemandeId() { return demandeId; }
    public void setDemandeId(Long value) { this.demandeId = value; }
    public DemandeAchat getDemande() { return demande; }
    public Long getFournisseurId() { return fournisseurId; }
    public void setFournisseurId(Long value) { this.fournisseurId = value; }
    public Fournisseur getFournisseur() { return fournisseur; }
    public Short getDelaiLivraisonJours() { return delaiLivraisonJours; }
    public void setDelaiLivraisonJours(Short value) { this.delaiLivraisonJours = value; }
    public Short getDelaiPaiementJours() { return delaiPaiementJours; }
    public void setDelaiPaiementJours(Short value) { this.delaiPaiementJours = value; }
    public LocalDate getDateOffre() { return dateOffre; }
    public void setDateOffre(LocalDate value) { this.dateOffre = value; }
    public String getConditionVente() { return conditionVente; }
    public void setConditionVente(String value) { this.conditionVente = value; }
    public Long getCreeParId() { return creeParId; }
    public void setCreeParId(Long value) { this.creeParId = value; }
    public Utilisateur getCreePar() { return creePar; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime value) { this.creeLe = value; }
}
