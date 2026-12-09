package mg.entreprise.gestionachats.dto.direction;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record DecisionDirectionForm(@NotNull Long choixOffreId, @NotBlank @Pattern(regexp="ACCEPTER|REFUSER") String decision, String commentaire) {}
