package mg.entreprise.gestionachats.controller.paiement;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Écrans du module Comptable. */
@Controller
public class PaiementController {
    @GetMapping("/comptable/paiements") public String liste(){return "paiement/liste";}
    @GetMapping("/comptable/ajouter-paiement") public String ajouter(){return "paiement/formulaire";}
    @GetMapping("/comptable/detail-paiement") public String detail(){return "paiement/detail";}
}
