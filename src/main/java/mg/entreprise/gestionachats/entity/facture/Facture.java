package mg.entreprise.gestionachats.entity.facture;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.commande.BonCommande;
import mg.entreprise.gestionachats.entity.referentiel.Fournisseur;

@Entity
@DynamicInsert
@Table(name = "factures", schema = "achats")
public class Facture {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "bon_commande_id", nullable = false)
    private Long bonCommandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_commande_id", insertable = false, updatable = false)
    private BonCommande bonCommande;
    @Column(name = "fournisseur_id", nullable = false)
    private Long fournisseurId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id", insertable = false, updatable = false)
    private Fournisseur fournisseur;
    @Column(name = "date_facture", nullable = false)
    private LocalDate dateFacture;
    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation = OffsetDateTime.now();
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public Long getBonCommandeId() { return bonCommandeId; }
    public void setBonCommandeId(Long value) { this.bonCommandeId = value; }
    public BonCommande getBonCommande() { return bonCommande; }
    public Long getFournisseurId() { return fournisseurId; }
    public void setFournisseurId(Long value) { this.fournisseurId = value; }
    public Fournisseur getFournisseur() { return fournisseur; }
    public LocalDate getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDate value) { this.dateFacture = value; }
    public OffsetDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(OffsetDateTime value) { this.dateCreation = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
