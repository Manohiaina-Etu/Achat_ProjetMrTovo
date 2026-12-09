package mg.entreprise.gestionachats.entity.reception;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.reception.BonReceptionLigne;
import mg.entreprise.gestionachats.entity.reception.BonRetour;

@Entity
@DynamicInsert
@Table(name = "bons_retour_lignes", schema = "achats")
public class BonRetourLigne {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "bon_retour_id", nullable = false)
    private Long bonRetourId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_retour_id", insertable = false, updatable = false)
    private BonRetour bonRetour;
    @Column(name = "bon_reception_ligne_id", nullable = false)
    private Long bonReceptionLigneId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_reception_ligne_id", insertable = false, updatable = false)
    private BonReceptionLigne bonReceptionLigne;
    @Column(name = "quantite_a_retourner", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantiteARetourner;
    @Column(name = "motif", nullable = false, length = 40)
    private String motif;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getBonRetourId() { return bonRetourId; }
    public void setBonRetourId(Long value) { this.bonRetourId = value; }
    public BonRetour getBonRetour() { return bonRetour; }
    public Long getBonReceptionLigneId() { return bonReceptionLigneId; }
    public void setBonReceptionLigneId(Long value) { this.bonReceptionLigneId = value; }
    public BonReceptionLigne getBonReceptionLigne() { return bonReceptionLigne; }
    public BigDecimal getQuantiteARetourner() { return quantiteARetourner; }
    public void setQuantiteARetourner(BigDecimal value) { this.quantiteARetourner = value; }
    public String getMotif() { return motif; }
    public void setMotif(String value) { this.motif = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
