package mg.entreprise.gestionachats.dto.facture;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record AvoirLigneForm(@NotNull Long factureLigneId, @NotNull @DecimalMin(value="0",inclusive=false) BigDecimal quantite) {}
