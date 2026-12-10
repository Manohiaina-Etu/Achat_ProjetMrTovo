package mg.entreprise.gestionachats.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;


@Entity
@DynamicInsert
@Table(name = "departements", schema = "achats")
public class Departement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    @jakarta.validation.constraints.NotBlank
    @jakarta.validation.constraints.Size(max = 40)
    private String code;
    @Column(name = "nom", nullable = false, length = 150)
    @jakarta.validation.constraints.NotBlank
    @jakarta.validation.constraints.Size(max = 150)
    private String nom;
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public String getNom() { return nom; }
    public void setNom(String value) { this.nom = value; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean value) { this.actif = value; }
}
