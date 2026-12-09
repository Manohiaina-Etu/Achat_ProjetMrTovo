package mg.entreprise.gestionachats.controller.achat;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class AchatController {
    @GetMapping({"/achats/demandes"})
    public String ecran0() { return "achat/liste-demandes"; }
    @GetMapping({"/achats/demandes/{code}"})
    public String ecran1() { return "achat/detail-demande"; }
}
