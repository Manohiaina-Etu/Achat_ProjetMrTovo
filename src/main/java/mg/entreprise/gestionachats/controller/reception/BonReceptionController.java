package mg.entreprise.gestionachats.controller.reception;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class BonReceptionController {
    @GetMapping({"/magasin/bons-reception","/direction/bons-reception"})
    public String ecran0() { return "reception/liste-bons-reception"; }
    @GetMapping({"/magasin/creer-bon-reception"})
    public String ecran1() { return "reception/creer-bon-reception"; }
}
