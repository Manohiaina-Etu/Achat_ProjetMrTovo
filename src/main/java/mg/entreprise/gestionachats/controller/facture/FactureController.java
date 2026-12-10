package mg.entreprise.gestionachats.controller.facture;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class FactureController {
    @GetMapping({"/comptable/factures","/direction/factures"})
    public String ecran0() { return "facture/liste"; }
    @GetMapping({"/comptable/ajouter-facture"})
    public String ecran1() { return "facture/formulaire"; }
    @GetMapping({"/comptable/detail-facture","/direction/detail-facture"})
    public String ecran2() { return "facture/detail"; }
}
