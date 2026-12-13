package mg.entreprise.gestionachats.controller.reception;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import mg.entreprise.gestionachats.dto.reception.BonRetourForm;
import mg.entreprise.gestionachats.service.reception.MagasinWorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BonRetourController {
    private final MagasinWorkflowService service;
    public BonRetourController(MagasinWorkflowService service){this.service=service;}
    @GetMapping("/magasin/bons-retour")
    public String liste(Principal principal,Model model){model.addAttribute("retours",service.listeRetoursMagasin(principal.getName()));return "reception/liste-bons-retour";}
    @GetMapping("/magasin/ajouter-bon-retour")
    public String ajouter(@RequestParam(required=false) Long bonReceptionId,Principal principal,Model model){
        model.addAttribute("form",new BonRetourForm(bonReceptionId,null,"AUTRE","",List.of()));
        model.addAttribute("receptions",service.receptionsUtilisablesRetour(principal.getName()));
        model.addAttribute("lignes",bonReceptionId==null?List.of():service.lignesRetourDisponibles(bonReceptionId,principal.getName()));
        return "reception/formulaire-bon-retour";
    }
    @PostMapping("/magasin/bons-retour")
    public String enregistrer(@Valid @ModelAttribute("form") BonRetourForm form,BindingResult result,Principal principal,Model model,RedirectAttributes flash){
        if(result.hasErrors()){model.addAttribute("receptions",service.receptionsUtilisablesRetour(principal.getName()));model.addAttribute("lignes",form.bonReceptionId()==null?List.of():service.lignesRetourDisponibles(form.bonReceptionId(),principal.getName()));return "reception/formulaire-bon-retour";}
        try {
            String code=service.creerRetour(principal.getName(),form);
            flash.addFlashAttribute("message","Bon de retour " + code + " créé en attente de validation.");
            return "redirect:/magasin/bons-retour";
        } catch (RuntimeException ex) {
            model.addAttribute("erreur",ex.getMessage());
            model.addAttribute("receptions",service.receptionsUtilisablesRetour(principal.getName()));
            model.addAttribute("lignes",form.bonReceptionId()==null?List.of():service.lignesRetourDisponibles(form.bonReceptionId(),principal.getName()));
            return "reception/formulaire-bon-retour";
        }
    }
    @GetMapping("/magasin/bons-retour/{code}")
    public String detail(@PathVariable String code,Principal principal,Model model){model.addAttribute("retour",service.retourMagasin(code,principal.getName()));model.addAttribute("lignes",service.lignesRetour(code));model.addAttribute("historique",service.historiqueRetour(code));return "reception/detail-bon-retour";}
    @GetMapping("/magasin/detail-bon-retour")
    public String detailAlias(@RequestParam String code,Principal principal,Model model){model.addAttribute("retour",service.retourMagasin(code,principal.getName()));model.addAttribute("lignes",service.lignesRetour(code));model.addAttribute("historique",service.historiqueRetour(code));return "reception/detail-bon-retour";}
    @PostMapping("/magasin/bons-retour/{code}/{action}")
    public String transition(@PathVariable String code,@PathVariable String action,Principal principal,RedirectAttributes flash){
        try { service.transitionRetour(principal.getName(),code,action);flash.addFlashAttribute("message","État du bon de retour mis à jour."); }
        catch (RuntimeException ex) { flash.addFlashAttribute("erreur",ex.getMessage()); }
        return "redirect:/magasin/bons-retour/"+code;
    }
}
