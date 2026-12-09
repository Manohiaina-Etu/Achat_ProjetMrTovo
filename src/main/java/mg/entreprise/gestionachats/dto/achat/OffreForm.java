package mg.entreprise.gestionachats.dto.achat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
public class OffreForm {
    @NotNull
    private Long fournisseurId;
    @NotNull
    private LocalDate dateOffre;
    @NotNull @Min(0)
    private Short delaiLivraisonJours;
    @NotNull @Min(0)
    private Short delaiPaiementJours;
    @NotNull @Size(max=8000)
    private String conditionVente = "";
    @NotEmpty @Size(max=100) @Valid
    private List<@NotNull @Valid OffreLigneForm> lignes = new ArrayList<>();
    public Long getFournisseurId() { return fournisseurId; }
    public void setFournisseurId(Long v) { fournisseurId=v; }
    public LocalDate getDateOffre() { return dateOffre; }
    public void setDateOffre(LocalDate v) { dateOffre=v; }
    public Short getDelaiLivraisonJours() { return delaiLivraisonJours; }
    public void setDelaiLivraisonJours(Short v) { delaiLivraisonJours=v; }
    public Short getDelaiPaiementJours() { return delaiPaiementJours; }
    public void setDelaiPaiementJours(Short v) { delaiPaiementJours=v; }
    public String getConditionVente() { return conditionVente; }
    public void setConditionVente(String v) { conditionVente=v; }
    public List<OffreLigneForm> getLignes() { return lignes; }
    public void setLignes(List<OffreLigneForm> v) { lignes=v; }
}
