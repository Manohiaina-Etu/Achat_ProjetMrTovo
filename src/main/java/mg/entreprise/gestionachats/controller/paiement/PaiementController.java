package mg.entreprise.gestionachats.controller.paiement;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Redirections de compatibilité vers les écrans du module Comptable. */
@Controller
public class PaiementController {
    @GetMapping("/comptable/ajouter-paiement") public String ajouter(){return "redirect:/comptable/paiements";}
    @GetMapping("/comptable/detail-paiement") public String detail(){return "redirect:/comptable/paiements";}
}
