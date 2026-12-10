package mg.entreprise.gestionachats.entity.facture;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/** Facture fournisseur, mappée sur le schéma achats défini dans achats_database.sql. */
@Entity
@Table(name = "factures", schema = "achats")
public class Facture {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String code;
    @Column(name = "bon_commande_id", nullable = false)
    private Long bonCommandeId;
    @Column(name = "fournisseur_id", nullable = false)
    private Long fournisseurId;
    @Column(name = "date_facture", nullable = false)
    private LocalDate dateFacture;
    @Column(name = "date_creation", insertable = false, updatable = false)
    private OffsetDateTime dateCreation;
    @Column(nullable = false)
    private String commentaire = "";

    public Facture() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Long getBonCommandeId() { return bonCommandeId; }
    public void setBonCommandeId(Long bonCommandeId) { this.bonCommandeId = bonCommandeId; }
    public Long getFournisseurId() { return fournisseurId; }
    public void setFournisseurId(Long fournisseurId) { this.fournisseurId = fournisseurId; }
    public LocalDate getDateFacture() { return dateFacture; }
    public void setDateFacture(LocalDate dateFacture) { this.dateFacture = dateFacture; }
    public OffsetDateTime getDateCreation() { return dateCreation; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
}
