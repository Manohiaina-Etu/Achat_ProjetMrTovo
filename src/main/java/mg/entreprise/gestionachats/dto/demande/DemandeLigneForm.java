package mg.entreprise.gestionachats.dto.demande;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
public class DemandeLigneForm {
    @NotNull
    private Long articleId;
    @NotNull @Size(max=4000)
    private String designation = "";
    @NotNull @DecimalMin(value="0",inclusive=false) @Digits(integer=11,fraction=3)
    private BigDecimal quantite;
    @NotNull
    private Long centreCoutId;
    public Long getArticleId() { return articleId; }
    public void setArticleId(Long v) { articleId=v; }
    public String getDesignation() { return designation; }
    public void setDesignation(String v) { designation=v; }
    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal v) { quantite=v; }
    public Long getCentreCoutId() { return centreCoutId; }
    public void setCentreCoutId(Long v) { centreCoutId=v; }
}
