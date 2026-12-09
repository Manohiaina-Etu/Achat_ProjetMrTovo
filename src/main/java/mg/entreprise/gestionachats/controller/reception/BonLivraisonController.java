package mg.entreprise.gestionachats.controller.reception;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class BonLivraisonController {
    @GetMapping({"/achats/bons-livraison"})
    public String ecran0() { return "reception/liste-bons-livraison"; }
}
