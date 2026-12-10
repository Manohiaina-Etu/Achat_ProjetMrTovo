package mg.entreprise.gestionachats.entity.facture;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "avoirs", schema = "achats")
public class Avoir {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String code;
    @Column(name = "facture_id", nullable = false)
    private Long factureId;
    @Column(name = "bon_reception_id")
    private Long bonReceptionId;
    @Column(name = "bon_retour_id")
    private Long bonRetourId;
    @Column(name = "date_avoir", nullable = false)
    private LocalDate dateAvoir;
    @Column(nullable = false)
    private String motif;
    @Column(nullable = false)
    private String commentaire = "";
    @Column(nullable = false)
    private String statut = "EN_ATTENTE";
    @Column(name = "cree_par_id", nullable = false)
    private Long creeParId;
    @Column(name = "cree_le", insertable = false, updatable = false)
    private OffsetDateTime creeLe;

    public Avoir() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Long getFactureId() { return factureId; }
    public void setFactureId(Long factureId) { this.factureId = factureId; }
    public Long getBonReceptionId() { return bonReceptionId; }
    public void setBonReceptionId(Long bonReceptionId) { this.bonReceptionId = bonReceptionId; }
    public Long getBonRetourId() { return bonRetourId; }
    public void setBonRetourId(Long bonRetourId) { this.bonRetourId = bonRetourId; }
    public LocalDate getDateAvoir() { return dateAvoir; }
    public void setDateAvoir(LocalDate dateAvoir) { this.dateAvoir = dateAvoir; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Long getCreeParId() { return creeParId; }
    public void setCreeParId(Long creeParId) { this.creeParId = creeParId; }
    public OffsetDateTime getCreeLe() { return creeLe; }
}
