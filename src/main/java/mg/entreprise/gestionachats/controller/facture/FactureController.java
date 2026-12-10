package mg.entreprise.gestionachats.controller.facture;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Écrans du module Comptable. */
@Controller
public class FactureController {
    @GetMapping("/comptable/factures") public String liste(){return "facture/liste";}
    @GetMapping("/comptable/ajouter-facture") public String ajouter(){return "facture/formulaire";}
    @GetMapping("/comptable/detail-facture") public String detail(){return "facture/detail";}
}
