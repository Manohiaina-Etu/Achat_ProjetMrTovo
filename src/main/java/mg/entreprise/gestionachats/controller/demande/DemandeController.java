package mg.entreprise.gestionachats.controller.demande;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class DemandeController {
    @GetMapping({"/demandes","/direction/demandes"})
    public String ecran0() { return "demande/liste"; }
    @GetMapping({"/demandes/nouvelle","/direction/ajouter-demande"})
    public String ecran1() { return "demande/formulaire"; }
    @GetMapping({"/demandes/{code}","/direction/detail-demande"})
    public String ecran2() { return "demande/detail"; }
}
