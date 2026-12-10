package mg.entreprise.gestionachats.controller.stock;

import java.security.Principal;
import mg.entreprise.gestionachats.repository.referentiel.UtilisateurRepository;
import mg.entreprise.gestionachats.service.reception.MagasinWorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StockController {
    private final MagasinWorkflowService service; private final UtilisateurRepository utilisateurs;
    public StockController(MagasinWorkflowService service,UtilisateurRepository utilisateurs){this.service=service;this.utilisateurs=utilisateurs;}
    @GetMapping("/magasin/stocks") public String stocks(Principal principal,Model model){var u=utilisateurs.findByNomUtilisateur(principal.getName()).orElseThrow();model.addAttribute("stocks",service.stock(u.getDepartementId()));return "stock/liste";}
    @GetMapping("/magasin/mouvements-stock") public String mouvements(Principal principal,Model model){var u=utilisateurs.findByNomUtilisateur(principal.getName()).orElseThrow();model.addAttribute("mouvements",service.mouvements(u.getDepartementId()));return "stock/detail";}
}
