package mg.entreprise.gestionachats.controller.commande;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class BonCommandeController {
    @GetMapping({"/achats/bons-commande","/direction/bons-commande"})
    public String ecran0() { return "commande/liste"; }
    @GetMapping({"/achats/bons-commande/nouveau"})
    public String ecran1() { return "achat/confirmation-bon-commande"; }
    @GetMapping({"/achats/bons-commande/{code}","/direction/detail-bc"})
    public String ecran2() { return "commande/detail"; }
}
