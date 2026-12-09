package mg.entreprise.gestionachats.entity.paiement;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.facture.Facture;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "paiements", schema = "achats")
public class Paiement {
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
    @Column(name = "date_paiement", nullable = false)
    private LocalDate datePaiement;
    @Column(name = "mode_paiement", nullable = false, length = 30)
    private String modePaiement;
    @Column(name = "reference_transaction", nullable = true, length = 120)
    private String referenceTransaction;
    @Column(name = "montant_paye", nullable = false, precision = 16, scale = 2)
    private BigDecimal montantPaye;
    @Column(name = "statut", nullable = false, length = 20)
    private String statut;
    @Column(name = "justificatif", nullable = true, columnDefinition = "text")
    private String justificatif;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";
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
    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate value) { this.datePaiement = value; }
    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String value) { this.modePaiement = value; }
    public String getReferenceTransaction() { return referenceTransaction; }
    public void setReferenceTransaction(String value) { this.referenceTransaction = value; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public void setMontantPaye(BigDecimal value) { this.montantPaye = value; }
    public String getStatut() { return statut; }
    public void setStatut(String value) { this.statut = value; }
    public String getJustificatif() { return justificatif; }
    public void setJustificatif(String value) { this.justificatif = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
    public Long getCreeParId() { return creeParId; }
    public void setCreeParId(Long value) { this.creeParId = value; }
    public Utilisateur getCreePar() { return creePar; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime value) { this.creeLe = value; }
}
