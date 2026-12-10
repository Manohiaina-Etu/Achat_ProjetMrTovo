package mg.entreprise.gestionachats.controller.reception;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import mg.entreprise.gestionachats.service.reception.BonLivraisonQueryService;
@Controller @RequestMapping("/achats/bons-livraison")
public class BonLivraisonController {
    private final BonLivraisonQueryService service;
    public BonLivraisonController(BonLivraisonQueryService s) {service=s;}
    @GetMapping public String liste(Model m) {m.addAttribute("livraisons",service.tous());return "reception/liste-bons-livraison";}
    @GetMapping("/{code}") public String detail(@PathVariable String code,Model m) {var d=service.detail(code);m.addAttribute("livraison",d);m.addAttribute("lignes",service.lignes((Long)d.get("id")));return "reception/detail-bon-livraison";}
}
