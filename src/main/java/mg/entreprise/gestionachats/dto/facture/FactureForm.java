package mg.entreprise.gestionachats.dto.facture;

import java.util.List;
import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record FactureForm(@NotNull Long bonCommandeId, @NotEmpty List<Long> bonsReceptionIds, @NotNull LocalDate dateFacture, String commentaire, @NotEmpty List<@Valid FactureLigneForm> lignes) {}
