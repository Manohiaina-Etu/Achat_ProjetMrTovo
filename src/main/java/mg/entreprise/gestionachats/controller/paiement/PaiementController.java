package mg.entreprise.gestionachats.controller.paiement;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class PaiementController {
    @GetMapping({"/comptable/paiements","/direction/paiements"})
    public String ecran0() { return "paiement/liste"; }
    @GetMapping({"/comptable/ajouter-paiement"})
    public String ecran1() { return "paiement/formulaire"; }
    @GetMapping({"/comptable/detail-paiement","/direction/detail-paiement"})
    public String ecran2() { return "paiement/detail"; }
}
