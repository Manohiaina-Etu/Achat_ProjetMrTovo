package mg.entreprise.gestionachats.entity.reception;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.reception.BonReception;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "bons_retour", schema = "achats")
public class BonRetour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "bon_reception_id", nullable = false)
    private Long bonReceptionId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_reception_id", insertable = false, updatable = false)
    private BonReception bonReception;
    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation = LocalDate.now();
    @Column(name = "date_retour_prevue", nullable = true)
    private LocalDate dateRetourPrevue;
    @Column(name = "motif", nullable = false, length = 40)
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

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public Long getBonReceptionId() { return bonReceptionId; }
    public void setBonReceptionId(Long value) { this.bonReceptionId = value; }
    public BonReception getBonReception() { return bonReception; }
    public LocalDate getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDate value) { this.dateCreation = value; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate value) { this.dateRetourPrevue = value; }
    public String getMotif() { return motif; }
    public void setMotif(String value) { this.motif = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
    public String getStatut() { return statut; }
    public void setStatut(String value) { this.statut = value; }
    public Long getCreeParId() { return creeParId; }
    public void setCreeParId(Long value) { this.creeParId = value; }
    public Utilisateur getCreePar() { return creePar; }
}
