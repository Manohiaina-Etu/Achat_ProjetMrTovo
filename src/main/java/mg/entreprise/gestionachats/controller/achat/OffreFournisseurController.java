package mg.entreprise.gestionachats.controller.achat;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import mg.entreprise.gestionachats.dto.achat.*;
import mg.entreprise.gestionachats.service.achat.*;
import mg.entreprise.gestionachats.service.demande.DemandeConsultationService;
import mg.entreprise.gestionachats.repository.ConsultationRepository;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
@Controller
public class OffreFournisseurController {
    private final OffreFournisseurService service; private final OffreFournisseurQueryService query; private final FournisseurQueryService fournisseurs; private final DemandeConsultationService demandes; private final ConsultationRepository q;
    public OffreFournisseurController(OffreFournisseurService s,OffreFournisseurQueryService o,FournisseurQueryService f,DemandeConsultationService d,ConsultationRepository q) {service=s;query=o;fournisseurs=f;demandes=d;this.q=q;}
    @GetMapping("/achats/fournisseurs") public String fournisseurs(Model m) {m.addAttribute("fournisseurs",fournisseurs.tous());return "achat/fournisseurs";}
    private void charger(String code,Principal p,Model m) {var d=demandes.detail(code,p.getName());service.verifierValidation((Long)d.get("id"));m.addAttribute("demande",d);m.addAttribute("fournisseurs",fournisseurs.tous());m.addAttribute("offres",query.offres(code));m.addAttribute("detailsOffres",query.lignes(code));m.addAttribute("lignesDemande",q.liste("select l.id,a.nom article,l.quantite from achats.demandes_achat_lignes l join achats.articles a on a.id=l.article_id where l.demande_id=? order by l.numero_ligne",d.get("id")));}
    @GetMapping("/achats/demandes/{code}/offres") public String offres(@PathVariable String code,Principal p,Model m) {m.addAttribute("form",new OffreForm());charger(code,p,m);return "achat/offres";}
    @PostMapping("/achats/demandes/{code}/offres") public String enregistrer(@PathVariable String code,@Valid @ModelAttribute("form") OffreForm f,BindingResult errors,Principal p,Model m,org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {
        if(!errors.hasErrors()) try {service.enregistrer(code,p.getName(),f);flash.addFlashAttribute("message","Offre fournisseur enregistrée.");return "redirect:/achats/demandes/"+code+"/offres";}catch(BusinessRuleException e){errors.reject("metier",e.getMessage());}
        charger(code,p,m);return "achat/offres";
    }
}
