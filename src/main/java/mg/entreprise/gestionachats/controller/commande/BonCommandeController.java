package mg.entreprise.gestionachats.controller.commande;

import java.security.Principal;
import mg.entreprise.gestionachats.service.commande.BonCommandeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Création Service Achat et consultation des bons de commande. */
@Controller
public class BonCommandeController {
    private final BonCommandeService service;

    public BonCommandeController(BonCommandeService service) {
        this.service = service;
    }

    @GetMapping({"/achats/bons-commande", "/direction/bons-commande"})
    public String liste(Model model) {
        model.addAttribute("commandes", service.tous());
        return "commande/liste";
    }

    @GetMapping("/achats/bons-commande/nouveau")
    public String nouveau(@RequestParam(required = false) String demande, Model model) {
        if (demande != null && !demande.isBlank()) {
            model.addAttribute("preparation", service.preparer(demande));
            model.addAttribute("code", demande);
        }
        return "achat/confirmation-bon-commande";
    }

    @PostMapping("/achats/bons-commande")
    public String creer(@RequestParam String demande, Principal principal, RedirectAttributes flash) {
        String code = service.creer(demande, principal.getName());
        flash.addFlashAttribute("message", "Bon de commande créé à partir de l’offre approuvée.");
        return "redirect:/achats/bons-commande/" + code;
    }

    @GetMapping({"/achats/bons-commande/{code}", "/direction/bons-commande/{code}"})
    public String detail(@PathVariable String code, Model model) {
        model.addAttribute("commande", service.detail(code));
        model.addAttribute("lignes", service.lignes(code));
        return "commande/detail";
    }

    @GetMapping("/direction/detail-bc")
    public String detailDirection(@RequestParam String commande, Model model) {
        return detail(commande, model);
    }
}
