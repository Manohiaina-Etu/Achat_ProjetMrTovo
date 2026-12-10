package mg.entreprise.gestionachats.dto.reception;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record BonReceptionLigneForm(@NotNull Long bonCommandeLigneId, @NotNull @DecimalMin("0") BigDecimal quantiteRecue, @NotNull @DecimalMin("0") BigDecimal quantiteAcceptee, @NotNull @DecimalMin("0") BigDecimal quantiteRefusee, String commentaire) {}
