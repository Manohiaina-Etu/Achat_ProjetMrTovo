package mg.entreprise.gestionachats.controller.commande;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import mg.entreprise.gestionachats.service.commande.BonCommandeService;
@Controller
public class BonCommandeController {
    private final BonCommandeService service;
    public BonCommandeController(BonCommandeService s) {service=s;}
    @GetMapping({"/achats/bons-commande", "/direction/bons-commande"}) public String liste(Model m) {m.addAttribute("commandes",service.tous());return "commande/liste";}
    @GetMapping("/achats/bons-commande/nouveau") public String nouveau(@RequestParam(required=false) String demande,Model m) {if(demande!=null && !demande.isBlank()){m.addAttribute("preparation",service.preparer(demande));m.addAttribute("code",demande);}return "achat/confirmation-bon-commande";}
    @PostMapping("/achats/bons-commande") public String creer(@RequestParam String demande,Principal p,org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {String code=service.creer(demande,p.getName());flash.addFlashAttribute("message","Bon de commande créé à partir de l’offre approuvée.");return "redirect:/achats/bons-commande/"+code;}
    @GetMapping({"/achats/bons-commande/{code}", "/direction/bons-commande/{code}"}) public String detail(@PathVariable String code,Model m) {m.addAttribute("commande",service.detail(code));m.addAttribute("lignes",service.lignes(code));return "commande/detail";}
    @GetMapping("/direction/detail-bc") public String detailDirection(@RequestParam String commande, Model m) { return detail(commande, m); }
}
