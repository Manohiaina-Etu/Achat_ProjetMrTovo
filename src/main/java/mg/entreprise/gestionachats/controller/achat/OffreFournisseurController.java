package mg.entreprise.gestionachats.controller.achat;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class OffreFournisseurController {
    @GetMapping({"/achats/fournisseurs","/achats/demandes/{code}/offres"})
    public String ecran0() { return "achat/offres"; }
}
