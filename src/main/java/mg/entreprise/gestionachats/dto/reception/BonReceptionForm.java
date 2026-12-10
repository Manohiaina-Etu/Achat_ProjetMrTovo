package mg.entreprise.gestionachats.dto.reception;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record BonReceptionForm(@NotNull Long bonCommandeId, @NotNull LocalDate dateReception, String remarque, @NotEmpty List<@Valid BonReceptionLigneForm> lignes) {}
