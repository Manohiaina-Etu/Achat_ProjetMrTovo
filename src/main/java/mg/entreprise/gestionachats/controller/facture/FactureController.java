package mg.entreprise.gestionachats.controller.facture;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class FactureController {
    @GetMapping("/direction/factures")
    public String ecran0() { return "facture/liste"; }
    @GetMapping("/direction/detail-facture")
    public String ecran2() { return "facture/detail"; }
}
