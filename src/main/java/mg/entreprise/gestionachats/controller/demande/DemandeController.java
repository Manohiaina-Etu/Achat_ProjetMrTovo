package mg.entreprise.gestionachats.controller.demande;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import mg.entreprise.gestionachats.dto.demande.*;
import mg.entreprise.gestionachats.service.demande.*;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import mg.entreprise.gestionachats.repository.ConsultationRepository;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
@Controller @RequestMapping("/demandes")
public class DemandeController {
    private final DemandeService service; private final DemandeConsultationService query; private final ConsultationRepository q; private final UtilisateurService users;
    public DemandeController(DemandeService s,DemandeConsultationService c,ConsultationRepository q,UtilisateurService u) {service=s;query=c;this.q=q;users=u;}
    @GetMapping public String liste(Principal p,Model m) {m.addAttribute("demandes",query.accessibles(p.getName()));m.addAttribute("achat",false); return "demande/liste";}
    private void references(Principal p,Model m) {var u=users.courant(p.getName());m.addAttribute("articles",q.liste("select id,nom from achats.articles where actif order by nom"));m.addAttribute("centres",q.liste("select id,code,libelle,exercice from achats.centres_de_cout where actif and departement_id=? order by exercice desc,code",u.getDepartementId()));m.addAttribute("utilisateur",u);}
    @GetMapping("/nouvelle") public String nouvelle(Principal p,Model m) {var f=new DemandeForm(); f.getLignes().add(new DemandeLigneForm());m.addAttribute("form",f);references(p,m);return "demande/formulaire";}
    @PostMapping public String creer(@Valid @ModelAttribute("form") DemandeForm f,BindingResult errors,Principal p,Model m,org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {
        if(!errors.hasErrors()) try { String code=service.creer(p.getName(),f);flash.addFlashAttribute("message","Demande enregistrée avec ses lignes et son historique.");return "redirect:/demandes/"+code; } catch(BusinessRuleException e) {errors.reject("metier",e.getMessage());}
        references(p,m);return "demande/formulaire";
    }
    @GetMapping("/{code}") public String detail(@PathVariable String code,Principal p,Model m) {var d=query.detail(code,p.getName());m.addAttribute("demande",d);m.addAttribute("lignes",query.lignes(code));m.addAttribute("historique",query.historique((Long)d.get("id")));m.addAttribute("achat",false);return "demande/detail";}
}
