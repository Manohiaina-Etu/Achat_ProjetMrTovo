package mg.entreprise.gestionachats.controller.direction;

import java.security.Principal;
import mg.entreprise.gestionachats.controller.demande.DemandeController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/** La Direction réutilise les consultations et formulaires Dev 1. */
@Controller
public class DemandeDirectionController {
    private final DemandeController demandes;

    public DemandeDirectionController(DemandeController demandes) {
        this.demandes = demandes;
    }

    @GetMapping("/direction/demandes")
    public String liste(Principal principal, Model model) {
        return demandes.liste(principal, model);
    }

    @GetMapping("/direction/ajouter-demande")
    public String nouvelle(Principal principal, Model model) {
        return demandes.nouvelle(principal, model);
    }

    @GetMapping("/direction/detail-demande")
    public String detail(@RequestParam String demande, Principal principal, Model model) {
        return demandes.detail(demande, principal, model);
    }
}
