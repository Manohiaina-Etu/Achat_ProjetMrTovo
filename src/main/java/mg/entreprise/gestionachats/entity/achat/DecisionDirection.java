package mg.entreprise.gestionachats.entity.achat;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.achat.ChoixOffre;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "decisions_direction", schema = "achats")
public class DecisionDirection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "choix_offre_id", nullable = false)
    private Long choixOffreId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "choix_offre_id", insertable = false, updatable = false)
    private ChoixOffre choixOffre;
    @Column(name = "decision", nullable = false, length = 12)
    private String decision;
    @Column(name = "decide_par_id", nullable = false)
    private Long decideParId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decide_par_id", insertable = false, updatable = false)
    private Utilisateur decidePar;
    @Column(name = "date_decision", nullable = false)
    private OffsetDateTime dateDecision;
    @Column(name = "commentaire", nullable = false, columnDefinition = "text")
    private String commentaire = "";

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getChoixOffreId() { return choixOffreId; }
    public void setChoixOffreId(Long value) { this.choixOffreId = value; }
    public ChoixOffre getChoixOffre() { return choixOffre; }
    public String getDecision() { return decision; }
    public void setDecision(String value) { this.decision = value; }
    public Long getDecideParId() { return decideParId; }
    public void setDecideParId(Long value) { this.decideParId = value; }
    public Utilisateur getDecidePar() { return decidePar; }
    public OffsetDateTime getDateDecision() { return dateDecision; }
    public void setDateDecision(OffsetDateTime value) { this.dateDecision = value; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String value) { this.commentaire = value; }
}
