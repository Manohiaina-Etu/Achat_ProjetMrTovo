package mg.entreprise.gestionachats;

import java.math.BigDecimal;
import java.util.List;
import java.util.Collections;
import mg.entreprise.gestionachats.service.achat.MontantsOffre;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MontantsOffreTests {
    @Test void quantitesFractionnairesEtTva() {
        var montant=MontantsOffre.calculer(List.of(new MontantsOffre.Ligne(new BigDecimal("2.500"),new BigDecimal("125.30"),new BigDecimal("20"))));
        assertEquals(new BigDecimal("313.25"),montant.ht());
        assertEquals(new BigDecimal("62.65"),montant.tva());
        assertEquals(new BigDecimal("375.90"),montant.ttc());
    }

    @Test void arrondiSurLeTotalCommeLaVuePostgres() {
        var ligne=new MontantsOffre.Ligne(new BigDecimal("0.001"),new BigDecimal("0.05"),new BigDecimal("20"));
        var montant=MontantsOffre.calculer(Collections.nCopies(100,ligne));
        assertEquals(new BigDecimal("0.01"),montant.ht());
        assertEquals(new BigDecimal("0.00"),montant.tva());
        assertEquals(new BigDecimal("0.01"),montant.ttc());
    }

    @Test void montantNonRepresentableDansLeSchemaEstRejete() {
        var ligne=new MontantsOffre.Ligne(new BigDecimal("100000000"),new BigDecimal("100000000"),BigDecimal.ZERO);
        assertThrows(BusinessRuleException.class,()->MontantsOffre.calculer(List.of(ligne)));
    }
}
