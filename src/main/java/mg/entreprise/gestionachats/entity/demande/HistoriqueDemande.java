package mg.entreprise.gestionachats.entity.demande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.demande.DemandeAchat;
import mg.entreprise.gestionachats.entity.referentiel.EtatAchat;
import mg.entreprise.gestionachats.entity.referentiel.Role;
import mg.entreprise.gestionachats.entity.referentiel.StatutDemande;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "historique_demandes", schema = "achats")
public class HistoriqueDemande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "demande_id", nullable = false)
    private Long demandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false)
    private DemandeAchat demande;
    @Column(name = "evenement_code", nullable = false, length = 60)
    private String evenementCode;
    @Column(name = "etat_id", nullable = false)
    private Long etatId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etat_id", insertable = false, updatable = false)
    private EtatAchat etat;
    @Column(name = "statut_id", nullable = false)
    private Long statutId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "statut_id", insertable = false, updatable = false)
    private StatutDemande statut;
    @Column(name = "utilisateur_id", nullable = false)
    private Long utilisateurId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", insertable = false, updatable = false)
    private Utilisateur utilisateur;
    @Column(name = "role_id", nullable = false)
    private Long roleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", insertable = false, updatable = false)
    private Role role;
    @Column(name = "date_evenement", nullable = false)
    private OffsetDateTime dateEvenement = OffsetDateTime.now();
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getDemandeId() { return demandeId; }
    public void setDemandeId(Long value) { this.demandeId = value; }
    public DemandeAchat getDemande() { return demande; }
    public String getEvenementCode() { return evenementCode; }
    public void setEvenementCode(String value) { this.evenementCode = value; }
    public Long getEtatId() { return etatId; }
    public void setEtatId(Long value) { this.etatId = value; }
    public EtatAchat getEtat() { return etat; }
    public Long getStatutId() { return statutId; }
    public void setStatutId(Long value) { this.statutId = value; }
    public StatutDemande getStatut() { return statut; }
    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long value) { this.utilisateurId = value; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public Long getRoleId() { return roleId; }
    public void setRoleId(Long value) { this.roleId = value; }
    public Role getRole() { return role; }
    public OffsetDateTime getDateEvenement() { return dateEvenement; }
    public void setDateEvenement(OffsetDateTime value) { this.dateEvenement = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
