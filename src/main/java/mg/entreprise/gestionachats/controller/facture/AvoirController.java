package mg.entreprise.gestionachats.controller.facture;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class AvoirController {
    @GetMapping({"/comptable/ajouter-avoir"})
    public String ecran0() { return "avoir/formulaire"; }
}
