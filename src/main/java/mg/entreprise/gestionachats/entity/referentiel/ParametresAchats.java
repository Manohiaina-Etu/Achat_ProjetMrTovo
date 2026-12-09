package mg.entreprise.gestionachats.entity.referentiel;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import org.hibernate.annotations.DynamicInsert;


@Entity
@DynamicInsert
@Table(name = "parametres_achats", schema = "achats")
public class ParametresAchats {
    @Id
    @Column(name = "id", nullable = false)
    private Short id;
    @Column(name = "nombre_max_offres", nullable = false)
    private Short nombreMaxOffres;

    public Short getId() { return id; }
    public void setId(Short value) { this.id = value; }
    public Short getNombreMaxOffres() { return nombreMaxOffres; }
    public void setNombreMaxOffres(Short value) { this.nombreMaxOffres = value; }
}
