package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.referentiel.CategorieArticle;

@Entity
@DynamicInsert
@Table(name = "articles", schema = "achats")
public class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "nom", nullable = false, length = 180)
    private String nom;
    @Column(name = "designation", nullable = false, columnDefinition = "text")
    private String designation = "";
    @Column(name = "categorie_id", nullable = true)
    private Long categorieId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id", insertable = false, updatable = false)
    private CategorieArticle categorie;
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public String getNom() { return nom; }
    public void setNom(String value) { this.nom = value; }
    public String getDesignation() { return designation; }
    public void setDesignation(String value) { this.designation = value; }
    public Long getCategorieId() { return categorieId; }
    public void setCategorieId(Long value) { this.categorieId = value; }
    public CategorieArticle getCategorie() { return categorie; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean value) { this.actif = value; }
}
