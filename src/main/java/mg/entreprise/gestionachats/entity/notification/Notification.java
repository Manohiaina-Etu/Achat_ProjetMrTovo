package mg.entreprise.gestionachats.entity.notification;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.demande.DemandeAchat;
import mg.entreprise.gestionachats.entity.reception.BonReception;
import mg.entreprise.gestionachats.entity.referentiel.Role;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;

@Entity
@DynamicInsert
@Table(name = "notifications", schema = "achats")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "destinataire_role_id", nullable = true)
    private Long destinataireRoleId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_role_id", insertable = false, updatable = false)
    private Role destinataireRole;
    @Column(name = "destinataire_user_id", nullable = true)
    private Long destinataireUserId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_user_id", insertable = false, updatable = false)
    private Utilisateur destinataireUser;
    @Column(name = "demande_id", nullable = true)
    private Long demandeId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", insertable = false, updatable = false)
    private DemandeAchat demande;
    @Column(name = "bon_reception_id", nullable = true)
    private Long bonReceptionId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_reception_id", insertable = false, updatable = false)
    private BonReception bonReception;
    @Column(name = "message", nullable = false, columnDefinition = "text")
    private String message;
    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe = OffsetDateTime.now();
    @Column(name = "lu_le", nullable = true)
    private OffsetDateTime luLe;

    public Long getId() { return id; }
    public void setId(Long value) { this.id = value; }
    public Long getDestinataireRoleId() { return destinataireRoleId; }
    public void setDestinataireRoleId(Long value) { this.destinataireRoleId = value; }
    public Role getDestinataireRole() { return destinataireRole; }
    public Long getDestinataireUserId() { return destinataireUserId; }
    public void setDestinataireUserId(Long value) { this.destinataireUserId = value; }
    public Utilisateur getDestinataireUser() { return destinataireUser; }
    public Long getDemandeId() { return demandeId; }
    public void setDemandeId(Long value) { this.demandeId = value; }
    public DemandeAchat getDemande() { return demande; }
    public Long getBonReceptionId() { return bonReceptionId; }
    public void setBonReceptionId(Long value) { this.bonReceptionId = value; }
    public BonReception getBonReception() { return bonReception; }
    public String getMessage() { return message; }
    public void setMessage(String value) { this.message = value; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime value) { this.creeLe = value; }
    public OffsetDateTime getLuLe() { return luLe; }
    public void setLuLe(OffsetDateTime value) { this.luLe = value; }
}
