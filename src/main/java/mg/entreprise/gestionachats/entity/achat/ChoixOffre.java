package mg.entreprise.gestionachats.entity.achat;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.achat.OffreFournisseur;
import mg.entreprise.gestionachats.entity.demande.DemandeAchat;
import mg.entreprise.gestionachats.entity.referentiel.CentreDeCout;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "choix_offres", schema = "achats")
public class ChoixOffre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "demande_id", nullable = false)
    private Long demandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false)
    private DemandeAchat demande;
    @Column(name = "offre_id", nullable = false)
    private Long offreId;
    @Column(name = "choisi_par_id", nullable = false)
    private Long choisiParId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choisi_par_id", insertable = false, updatable = false)
    private Utilisateur choisiPar;
    @Column(name = "date_choix", nullable = false)
    private OffsetDateTime dateChoix = OffsetDateTime.now();
    @Column(name = "montant_ttc", nullable = false, precision = 16, scale = 2)
    private BigDecimal montantTtc;
    @Column(name = "centre_cout_id", nullable = true)
    private Long centreCoutId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_cout_id", insertable = false, updatable = false)
    private CentreDeCout centreCout;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({@JoinColumn(name = "offre_id", referencedColumnName = "id", insertable = false, updatable = false), @JoinColumn(name = "demande_id", referencedColumnName = "demande_id", insertable = false, updatable = false)})
    private OffreFournisseur offre;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getDemandeId() { return demandeId; }
    public void setDemandeId(Long value) { this.demandeId = value; }
    public DemandeAchat getDemande() { return demande; }
    public Long getOffreId() { return offreId; }
    public void setOffreId(Long value) { this.offreId = value; }
    public Long getChoisiParId() { return choisiParId; }
    public void setChoisiParId(Long value) { this.choisiParId = value; }
    public Utilisateur getChoisiPar() { return choisiPar; }
    public OffsetDateTime getDateChoix() { return dateChoix; }
    public void setDateChoix(OffsetDateTime value) { this.dateChoix = value; }
    public BigDecimal getMontantTtc() { return montantTtc; }
    public void setMontantTtc(BigDecimal value) { this.montantTtc = value; }
    public Long getCentreCoutId() { return centreCoutId; }
    public void setCentreCoutId(Long value) { this.centreCoutId = value; }
    public CentreDeCout getCentreCout() { return centreCout; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean value) { this.actif = value; }
    public OffreFournisseur getOffre() { return offre; }
}
