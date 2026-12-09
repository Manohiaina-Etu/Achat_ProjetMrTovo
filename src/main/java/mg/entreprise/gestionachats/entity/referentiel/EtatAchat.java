package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;


@Entity
@DynamicInsert
@Table(name = "etats_achat", schema = "achats")
public class EtatAchat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 50)
    private String code;
    @Column(name = "libelle", nullable = false, length = 120)
    private String libelle;
    @Column(name = "ordre", nullable = false)
    private Short ordre;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String value) { this.libelle = value; }
    public Short getOrdre() { return ordre; }
    public void setOrdre(Short value) { this.ordre = value; }
}
