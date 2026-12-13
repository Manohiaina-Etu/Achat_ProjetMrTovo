package mg.entreprise.gestionachats.controller.achat;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import mg.entreprise.gestionachats.service.achat.*;
import mg.entreprise.gestionachats.service.commande.BonCommandeService;
import mg.entreprise.gestionachats.service.demande.DemandeConsultationService;
import mg.entreprise.gestionachats.repository.ConsultationRepository;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
@Controller @RequestMapping("/achats/demandes")
public class AchatController {
    private final AchatService service; private final DemandeConsultationService demandes; private final OffreFournisseurService offres; private final BonCommandeService commandes; private final ConsultationRepository q;
    public AchatController(AchatService s,DemandeConsultationService d,OffreFournisseurService o,BonCommandeService commandes,ConsultationRepository q) {service=s;demandes=d;offres=o;this.commandes=commandes;this.q=q;}
    @GetMapping public String liste(@RequestParam(required=false) String code,Model m) {if(code!=null && !code.isBlank()) return "redirect:/achats/demandes/"+org.springframework.web.util.UriUtils.encodePathSegment(code.strip(),java.nio.charset.StandardCharsets.UTF_8);m.addAttribute("demandes",service.aTraiter());m.addAttribute("achat",true);return "demande/liste";}
    @GetMapping("/{code}") public String detail(@PathVariable String code,Principal p,Model m) {
        var d=demandes.detail(code,p.getName());var id=(Long)d.get("id");m.addAttribute("demande",d);m.addAttribute("lignes",demandes.lignes(code));m.addAttribute("historique",demandes.historique(id));m.addAttribute("achat",true);m.addAttribute("retour","/achats/demandes");m.addAttribute("transmissionAutorisee",service.transmissible(d));var diagnostic=service.diagnostic(id);m.addAttribute("diagnostic",diagnostic);m.addAttribute("estimation",service.estimation(diagnostic));m.addAttribute("totaux",q.un("select * from achats.v_demandes_achat_totaux where demande_id=?",id));
        try {offres.verifierValidation(id);m.addAttribute("offresAutorisees",true);}catch(BusinessRuleException e){m.addAttribute("offresAutorisees",false);m.addAttribute("validationMessage",e.getMessage());}
        try {commandes.preparer(code);m.addAttribute("creationBcAutorisee",true);}catch(BusinessRuleException e){m.addAttribute("creationBcAutorisee",false);}
        return "demande/detail";
    }
    @PostMapping("/{code}/lignes/{ligneId}/quantite")
    public String modifierQuantite(@PathVariable String code, @PathVariable Long ligneId,
                                   @RequestParam java.math.BigDecimal quantite) {
        service.modifierQuantite(code, ligneId, quantite);
        return "redirect:/achats/demandes/" + org.springframework.web.util.UriUtils.encodePathSegment(
                code, java.nio.charset.StandardCharsets.UTF_8);
    }

    @PostMapping("/{code}/transmettre") public String transmettre(@PathVariable String code,@RequestParam(defaultValue="") String commentaire,Principal p,org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {service.transmettre(code,p.getName(),commentaire);flash.addFlashAttribute("message","Demande transmise au circuit de validation du montant.");return "redirect:/achats/demandes/"+code;}
}
