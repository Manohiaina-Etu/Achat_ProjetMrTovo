package mg.entreprise.gestionachats.entity.facture;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.facture.Facture;
import mg.entreprise.gestionachats.entity.reception.BonReception;
import mg.entreprise.gestionachats.entity.reception.BonRetour;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "avoirs", schema = "achats")
public class Avoir {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "facture_id", nullable = false)
    private Long factureId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id", insertable = false, updatable = false)
    private Facture facture;
    @Column(name = "bon_reception_id", nullable = true)
    private Long bonReceptionId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_reception_id", insertable = false, updatable = false)
    private BonReception bonReception;
    @Column(name = "bon_retour_id", nullable = true)
    private Long bonRetourId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_retour_id", insertable = false, updatable = false)
    private BonRetour bonRetour;
    @Column(name = "date_avoir", nullable = false)
    private LocalDate dateAvoir;
    @Column(name = "motif", nullable = false, columnDefinition = "text")
    private String motif;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";
    @Column(name = "statut", nullable = false, length = 20)
    private String statut;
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
    public Long getFactureId() { return factureId; }
    public void setFactureId(Long value) { this.factureId = value; }
    public Facture getFacture() { return facture; }
    public Long getBonReceptionId() { return bonReceptionId; }
    public void setBonReceptionId(Long value) { this.bonReceptionId = value; }
    public BonReception getBonReception() { return bonReception; }
    public Long getBonRetourId() { return bonRetourId; }
    public void setBonRetourId(Long value) { this.bonRetourId = value; }
    public BonRetour getBonRetour() { return bonRetour; }
    public LocalDate getDateAvoir() { return dateAvoir; }
    public void setDateAvoir(LocalDate value) { this.dateAvoir = value; }
    public String getMotif() { return motif; }
    public void setMotif(String value) { this.motif = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
    public String getStatut() { return statut; }
    public void setStatut(String value) { this.statut = value; }
    public Long getCreeParId() { return creeParId; }
    public void setCreeParId(Long value) { this.creeParId = value; }
    public Utilisateur getCreePar() { return creePar; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime value) { this.creeLe = value; }
}
