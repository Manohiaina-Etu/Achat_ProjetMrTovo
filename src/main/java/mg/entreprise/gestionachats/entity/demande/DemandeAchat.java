package mg.entreprise.gestionachats.entity.demande;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.Departement;
import mg.entreprise.gestionachats.entity.referentiel.CentreDeCout;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "demandes_achat", schema = "achats")
public class DemandeAchat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "demandeur_id", nullable = false)
    private Long demandeurId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demandeur_id", insertable = false, updatable = false)
    private Utilisateur demandeur;
    @Column(name = "departement_id", nullable = false)
    private Long departementId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departement_id", insertable = false, updatable = false)
    private Departement departement;
    @Column(name = "centre_cout_id", nullable = true)
    private Long centreCoutId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "centre_cout_id", insertable = false, updatable = false)
    private CentreDeCout centreCout;
    @Column(name = "justification", nullable = false, columnDefinition = "text")
    private String justification;
    @Column(name = "date_souhaitee", nullable = false)
    private LocalDate dateSouhaitee;
    @Column(name = "date_demande", nullable = false)
    private LocalDate dateDemande = LocalDate.now();
    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public Long getDemandeurId() { return demandeurId; }
    public void setDemandeurId(Long value) { this.demandeurId = value; }
    public Utilisateur getDemandeur() { return demandeur; }
    public Long getDepartementId() { return departementId; }
    public void setDepartementId(Long value) { this.departementId = value; }
    public Departement getDepartement() { return departement; }
    public Long getCentreCoutId() { return centreCoutId; }
    public void setCentreCoutId(Long value) { this.centreCoutId = value; }
    public CentreDeCout getCentreCout() { return centreCout; }
    public String getJustification() { return justification; }
    public void setJustification(String value) { this.justification = value; }
    public LocalDate getDateSouhaitee() { return dateSouhaitee; }
    public void setDateSouhaitee(LocalDate value) { this.dateSouhaitee = value; }
    public LocalDate getDateDemande() { return dateDemande; }
    public void setDateDemande(LocalDate value) { this.dateDemande = value; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime value) { this.creeLe = value; }
}
