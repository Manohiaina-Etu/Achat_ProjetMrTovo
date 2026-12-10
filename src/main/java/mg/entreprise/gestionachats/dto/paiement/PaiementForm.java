package mg.entreprise.gestionachats.dto.paiement;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record PaiementForm(@NotNull Long factureId, @NotNull LocalDate datePaiement, @NotBlank String modePaiement, String referenceTransaction, @NotNull @DecimalMin(value="0",inclusive=false) BigDecimal montantPaye, String justificatif, String commentaire) {}
