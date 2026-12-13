package mg.entreprise.gestionachats.controller.reception;

import jakarta.validation.Valid;
import java.security.Principal;
import mg.entreprise.gestionachats.dto.reception.BonReceptionForm;
import mg.entreprise.gestionachats.service.reception.MagasinWorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BonReceptionController {
    private final MagasinWorkflowService service;
    public BonReceptionController(MagasinWorkflowService service){this.service=service;}

    @GetMapping("/magasin/bons-reception")
    public String listeMagasin(Principal principal,Model model){model.addAttribute("receptions",service.receptionsMagasin(principal.getName()));return "reception/liste-bons-reception";}
    @GetMapping("/direction/bons-reception")
    public String listeDirection(Model model){model.addAttribute("receptions",service.receptions());return "reception/liste-bons-reception";}
    @GetMapping("/magasin/creer-bon-reception")
    public String creer(@RequestParam(required=false) Long bonCommandeId,Model model){
        var form=new BonReceptionForm(bonCommandeId,java.time.LocalDate.now(),"",java.util.List.of());
        model.addAttribute("form",form);model.addAttribute("commandes",service.commandesARecevoir());
        model.addAttribute("lignes",bonCommandeId==null?java.util.List.of():service.lignesCommande(bonCommandeId));
        return "reception/creer-bon-reception";
    }
    @PostMapping("/magasin/bons-reception")
    public String enregistrer(@Valid @ModelAttribute("form") BonReceptionForm form,BindingResult result,Principal principal,Model model,RedirectAttributes flash){
        if(result.hasErrors()){model.addAttribute("commandes",service.commandesARecevoir());model.addAttribute("lignes",service.lignesCommande(form.bonCommandeId()));return "reception/creer-bon-reception";}
        try {
            String code=service.creerReception(principal.getName(),form);
            flash.addFlashAttribute("message","Bon de réception " + code + " enregistré.");
            return "redirect:/magasin/bons-reception";
        } catch (RuntimeException ex) {
            model.addAttribute("erreur",ex.getMessage());
            model.addAttribute("commandes",service.commandesARecevoir());
            model.addAttribute("lignes",service.lignesCommande(form.bonCommandeId()));
            return "reception/creer-bon-reception";
        }
    }
    @GetMapping("/magasin/bons-reception/{id}")
    public String detailMagasin(@PathVariable Long id,Principal principal,Model model){return detail(id,service.receptionMagasin(id,principal.getName()),model);}
    @GetMapping("/direction/bons-reception/{id}")
    public String detailDirection(@PathVariable Long id,Model model){return detail(id,service.reception(id),model);}
    private String detail(Long id,java.util.Map<String,Object> rec,Model model){model.addAttribute("reception",rec);model.addAttribute("lignes",service.lignesReception((String)rec.get("id_bon_reception")));return "reception/detail-bon-reception";}
}
