package mg.entreprise.gestionachats.dto.validation;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record DecisionMontantForm(@NotNull Long demandeId, @NotNull Long statutId, String commentaire) {}
