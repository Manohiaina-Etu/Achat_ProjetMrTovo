package mg.entreprise.gestionachats.entity.commande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.achat.ChoixOffre;
import mg.entreprise.gestionachats.entity.demande.DemandeAchat;
import mg.entreprise.gestionachats.entity.referentiel.Fournisseur;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "bons_commande", schema = "achats")
public class BonCommande {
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
    @Column(name = "choix_offre_id", nullable = false)
    private Long choixOffreId;
    @Column(name = "fournisseur_id", nullable = false)
    private Long fournisseurId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id", insertable = false, updatable = false)
    private Fournisseur fournisseur;
    @Column(name = "delai_livraison_jours", nullable = false)
    private Short delaiLivraisonJours;
    @Column(name = "delai_paiement_jours", nullable = false)
    private Short delaiPaiementJours;
    @Column(name = "condition_vente", nullable = false, columnDefinition = "text")
    private String conditionVente = "";
    @Column(name = "statut", nullable = false, length = 20)
    private String statut;
    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation = OffsetDateTime.now();
    @Column(name = "cree_par_id", nullable = false)
    private Long creeParId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cree_par_id", insertable = false, updatable = false)
    private Utilisateur creePar;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({@JoinColumn(name = "choix_offre_id", referencedColumnName = "id", insertable = false, updatable = false), @JoinColumn(name = "demande_id", referencedColumnName = "demande_id", insertable = false, updatable = false)})
    private ChoixOffre choixOffre;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public Long getDemandeId() { return demandeId; }
    public void setDemandeId(Long value) { this.demandeId = value; }
    public DemandeAchat getDemande() { return demande; }
    public Long getChoixOffreId() { return choixOffreId; }
    public void setChoixOffreId(Long value) { this.choixOffreId = value; }
    public Long getFournisseurId() { return fournisseurId; }
    public void setFournisseurId(Long value) { this.fournisseurId = value; }
    public Fournisseur getFournisseur() { return fournisseur; }
    public Short getDelaiLivraisonJours() { return delaiLivraisonJours; }
    public void setDelaiLivraisonJours(Short value) { this.delaiLivraisonJours = value; }
    public Short getDelaiPaiementJours() { return delaiPaiementJours; }
    public void setDelaiPaiementJours(Short value) { this.delaiPaiementJours = value; }
    public String getConditionVente() { return conditionVente; }
    public void setConditionVente(String value) { this.conditionVente = value; }
    public String getStatut() { return statut; }
    public void setStatut(String value) { this.statut = value; }
    public OffsetDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(OffsetDateTime value) { this.dateCreation = value; }
    public Long getCreeParId() { return creeParId; }
    public void setCreeParId(Long value) { this.creeParId = value; }
    public Utilisateur getCreePar() { return creePar; }
    public ChoixOffre getChoixOffre() { return choixOffre; }
}
