package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;


@Entity
@DynamicInsert
@Table(name = "fournisseurs", schema = "achats")
public class Fournisseur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "nom", nullable = false, length = 180)
    private String nom;
    @Column(name = "telephone", nullable = true, length = 40)
    private String telephone;
    @Column(name = "email", nullable = true, length = 254)
    private String email;
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public String getNom() { return nom; }
    public void setNom(String value) { this.nom = value; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String value) { this.telephone = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { this.email = value; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean value) { this.actif = value; }
}
