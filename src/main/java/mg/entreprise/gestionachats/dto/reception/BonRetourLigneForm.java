package mg.entreprise.gestionachats.dto.reception;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record BonRetourLigneForm(@NotNull Long bonReceptionLigneId, @NotNull @DecimalMin(value="0",inclusive=false) BigDecimal quantiteARetourner, @NotBlank String motif, String commentaire) {}
