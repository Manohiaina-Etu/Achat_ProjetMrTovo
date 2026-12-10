package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.Departement;
import mg.entreprise.gestionachats.entity.referentiel.Role;

@Entity
@DynamicInsert
@Table(name = "utilisateurs", schema = "achats")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "code", nullable = false, length = 40)
    private String code;
    @Column(name = "nom", nullable = false, length = 160)
    private String nom;
    @Column(name = "nom_utilisateur", nullable = false, length = 100)
    private String nomUtilisateur;
    @Column(name = "email", nullable = true, length = 254)
    private String email;
    @Column(name = "mot_de_passe_hash", nullable = true, columnDefinition = "text")
    private String motDePasseHash;
    @Column(name = "role_id", nullable = false)
    private Long roleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", insertable = false, updatable = false)
    private Role role;
    @Column(name = "departement_id", nullable = true)
    private Long departementId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departement_id", insertable = false, updatable = false)
    private Departement departement;
    @Column(name = "actif", nullable = false)
    private Boolean actif = true;
    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { this.code = value; }
    public String getNom() { return nom; }
    public void setNom(String value) { this.nom = value; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String value) { this.nomUtilisateur = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { this.email = value; }
    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String value) { this.motDePasseHash = value; }
    public Long getRoleId() { return roleId; }
    public void setRoleId(Long value) { this.roleId = value; }
    public Role getRole() { return role; }
    public Long getDepartementId() { return departementId; }
    public void setDepartementId(Long value) { this.departementId = value; }
    public Departement getDepartement() { return departement; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean value) { this.actif = value; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime value) { this.creeLe = value; }
}
