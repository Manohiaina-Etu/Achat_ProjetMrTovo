package mg.entreprise.gestionachats.dto.reception;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record BonRetourForm(@NotNull Long bonReceptionId, LocalDate dateRetourPrevue, @NotBlank String motif, String commentaire, @NotEmpty List<@Valid BonRetourLigneForm> lignes) {}
