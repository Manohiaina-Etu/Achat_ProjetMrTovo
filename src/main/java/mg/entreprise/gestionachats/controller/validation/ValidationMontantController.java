package mg.entreprise.gestionachats.controller.validation;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class ValidationMontantController {
    @GetMapping({"/finance/validation-demandes","/comptable/validation-demandes"})
    public String ecran0() { return "validation/montants"; }
    @GetMapping({"/finance/detail-validation-demande","/comptable/detail-validation-demande"})
    public String ecran1() { return "validation/detail-montant"; }
}
