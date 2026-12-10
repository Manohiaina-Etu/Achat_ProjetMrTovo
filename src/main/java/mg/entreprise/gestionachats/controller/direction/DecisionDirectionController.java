package mg.entreprise.gestionachats.controller.direction;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class DecisionDirectionController {
    @GetMapping({"/direction/validation-offres"})
    public String ecran0() { return "direction/offres"; }
    @GetMapping({"/direction/detail-validation-offre"})
    public String ecran1() { return "direction/detail-offre"; }
}
