package mg.entreprise.gestionachats.controller.reception;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class BonRetourController {
    @GetMapping({"/magasin/bons-retour"})
    public String ecran0() { return "reception/liste-bons-retour"; }
    @GetMapping({"/magasin/ajouter-bon-retour"})
    public String ecran1() { return "reception/formulaire-bon-retour"; }
    @GetMapping({"/magasin/detail-bon-retour"})
    public String ecran2() { return "reception/detail-bon-retour"; }
}
