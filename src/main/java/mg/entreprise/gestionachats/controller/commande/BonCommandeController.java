package mg.entreprise.gestionachats.controller.commande;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Écrans du Service Achat. */
@Controller
public class BonCommandeController {
    @GetMapping("/achats/bons-commande") public String liste(){return "commande/liste";}
    @GetMapping("/achats/bons-commande/nouveau") public String creer(){return "achat/confirmation-bon-commande";}
    @GetMapping("/achats/bons-commande/{code}") public String detail(){return "commande/detail";}
}
