package mg.entreprise.gestionachats.entity.paiement;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "paiements", schema = "achats")
public class Paiement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String code;
    @Column(name = "facture_id", nullable = false)
    private Long factureId;
    @Column(name = "date_paiement", nullable = false)
    private LocalDate datePaiement;
    @Column(name = "mode_paiement", nullable = false, length = 30)
    private String modePaiement;
    @Column(name = "reference_transaction", length = 120)
    private String referenceTransaction;
    @Column(name = "montant_paye", nullable = false, precision = 16, scale = 2)
    private BigDecimal montantPaye;
    @Column(nullable = false, length = 20)
    private String statut = "EN_PREPARATION";
    private String justificatif;
    @Column(nullable = false)
    private String commentaire = "";
    @Column(name = "cree_par_id", nullable = false)
    private Long creeParId;
    @Column(name = "cree_le", insertable = false, updatable = false)
    private OffsetDateTime creeLe;

    public Paiement() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Long getFactureId() { return factureId; }
    public void setFactureId(Long factureId) { this.factureId = factureId; }
    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate datePaiement) { this.datePaiement = datePaiement; }
    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }
    public String getReferenceTransaction() { return referenceTransaction; }
    public void setReferenceTransaction(String referenceTransaction) { this.referenceTransaction = referenceTransaction; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getJustificatif() { return justificatif; }
    public void setJustificatif(String justificatif) { this.justificatif = justificatif; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public Long getCreeParId() { return creeParId; }
    public void setCreeParId(Long creeParId) { this.creeParId = creeParId; }
    public OffsetDateTime getCreeLe() { return creeLe; }
}
