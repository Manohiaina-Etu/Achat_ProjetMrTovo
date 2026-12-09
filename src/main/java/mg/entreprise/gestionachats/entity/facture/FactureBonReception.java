package mg.entreprise.gestionachats.entity.facture;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;
import mg.entreprise.gestionachats.entity.facture.Facture;
import mg.entreprise.gestionachats.entity.reception.BonReception;

@Entity
@DynamicInsert
@Table(name = "facture_bons_reception", schema = "achats")
@IdClass(FactureBonReception.Key.class)
public class FactureBonReception {
    @Id
    @Column(name = "facture_id", nullable = false)
    private Long factureId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "facture_id", insertable = false, updatable = false)
    private Facture facture;
    @Id
    @Column(name = "bon_reception_id", nullable = false)
    private Long bonReceptionId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bon_reception_id", insertable = false, updatable = false)
    private BonReception bonReception;

    public Long getFactureId() { return factureId; }
    public void setFactureId(Long value) { this.factureId = value; }
    public Facture getFacture() { return facture; }
    public Long getBonReceptionId() { return bonReceptionId; }
    public void setBonReceptionId(Long value) { this.bonReceptionId = value; }
    public BonReception getBonReception() { return bonReception; }
    public static class Key implements java.io.Serializable {
        public Long factureId;
        public Long bonReceptionId;
        public Key() {}
        @Override public boolean equals(Object o) { return o instanceof Key k && java.util.Objects.equals(factureId, k.factureId) && java.util.Objects.equals(bonReceptionId, k.bonReceptionId); }
        @Override public int hashCode() { return java.util.Objects.hash(factureId, bonReceptionId); }
    }

}
