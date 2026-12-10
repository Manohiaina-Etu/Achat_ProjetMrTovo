package mg.entreprise.gestionachats.controller.facture;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Écrans du module Comptable. */
@Controller
public class FactureController {
    @GetMapping("/comptable/factures") public String liste(){return "facture/liste";}
    @GetMapping("/comptable/ajouter-facture") public String ajouter(){return "facture/formulaire";}
    @GetMapping("/comptable/detail-facture") public String detail(){return "facture/detail";}
    @GetMapping("/direction/factures")
    public String ecran0() { return "facture/liste"; }
    @GetMapping("/direction/detail-facture")
    public String ecran2() { return "facture/detail"; }
}
