package mg.entreprise.gestionachats.dto.achat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
public class OffreLigneForm {
    @NotNull
    private Long demandeLigneId;
    @NotNull @DecimalMin("0.01") @Digits(integer=14,fraction=2)
    private BigDecimal prixUnitaireHt;
    @NotNull @DecimalMin("0") @DecimalMax("100") @Digits(integer=3,fraction=2)
    private BigDecimal tauxTva;
    public Long getDemandeLigneId() { return demandeLigneId; }
    public void setDemandeLigneId(Long v) { demandeLigneId=v; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal v) { prixUnitaireHt=v; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal v) { tauxTva=v; }
}
