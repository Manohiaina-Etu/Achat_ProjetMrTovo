package mg.entreprise.gestionachats.dto.demande;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
public class DemandeForm {
    @NotBlank @Size(max=8000)
    private String justification;
    @NotNull @FutureOrPresent
    private LocalDate dateSouhaitee;
    @NotEmpty @Size(max=100) @Valid
    private List<@NotNull @Valid DemandeLigneForm> lignes = new ArrayList<>();
    public String getJustification() { return justification; }
    public void setJustification(String v) { justification=v; }
    public LocalDate getDateSouhaitee() { return dateSouhaitee; }
    public void setDateSouhaitee(LocalDate v) { dateSouhaitee=v; }
    public List<DemandeLigneForm> getLignes() { return lignes; }
    public void setLignes(List<DemandeLigneForm> v) { lignes=v; }
}
