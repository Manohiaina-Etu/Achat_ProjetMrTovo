package mg.entreprise.gestionachats.dto.facture;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record FactureLigneForm(@NotNull Long bonReceptionLigneId, @NotNull Long articleId, @NotNull @DecimalMin(value="0",inclusive=false) BigDecimal quantite, @NotNull @DecimalMin("0") BigDecimal prixUnitaireHt, @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal tauxTva) {}
