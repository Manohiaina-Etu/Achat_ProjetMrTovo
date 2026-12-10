package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.Departement;

@Entity
@DynamicInsert
@Table(name = "magasins", schema = "achats")
public class Magasin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "libelle", nullable = false, length = 150)
    private String libelle;
    @Column(name = "departement_id", nullable = true)
    private Long departementId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departement_id", insertable = false, updatable = false)
    private Departement departement;
    @Column(name = "statut", nullable = false, length = 20)
    private String statut;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String value) { this.libelle = value; }
    public Long getDepartementId() { return departementId; }
    public void setDepartementId(Long value) { this.departementId = value; }
    public Departement getDepartement() { return departement; }
    public String getStatut() { return statut; }
    public void setStatut(String value) { this.statut = value; }
}
