package mg.entreprise.gestionachats.controller.validation;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class ValidationOffreController {
    @GetMapping({"/finance/validation-offres","/comptable/validation-offres"})
    public String ecran0() { return "validation/offres"; }
}
