package mg.entreprise.gestionachats.dto.facture;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record AvoirForm(@NotNull Long factureId, Long bonReceptionId, Long bonRetourId, @NotNull LocalDate dateAvoir, @NotBlank String motif, String commentaire, @NotEmpty List<@Valid AvoirLigneForm> lignes) {}
