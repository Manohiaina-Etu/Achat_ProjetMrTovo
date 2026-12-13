package mg.entreprise.gestionachats.controller.direction;

import jakarta.validation.Valid;
import java.security.Principal;
import mg.entreprise.gestionachats.dto.direction.DecisionDirectionForm;
import mg.entreprise.gestionachats.service.direction.DecisionDirectionServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DecisionDirectionController {
    private final DecisionDirectionServiceImpl service;
    private final mg.entreprise.gestionachats.service.ValidationAchatsService validations;

    public DecisionDirectionController(DecisionDirectionServiceImpl service,
            mg.entreprise.gestionachats.service.ValidationAchatsService validations) {
        this.service = service;
        this.validations = validations;
    }

    private void chargerComparaison(Long choixId, Model model) {
        var offre = service.detailOffre(choixId);
        String code = (String) offre.get("id_demande");
        var offres = validations.offres(code);
        model.addAttribute("offre", offre);
        model.addAttribute("offreSelectionneeId", offre.get("offre_id"));
        model.addAttribute("lignes", service.lignesOffre(choixId));
        model.addAttribute("offres", offres);
        model.addAttribute("comparaison", validations.comparaison(code, offres));
    }

    @GetMapping("/direction/validation-offres")
    public String offres(Model model){model.addAttribute("offres",service.offresEnAttente());return "direction/offres";}
    @GetMapping("/direction/detail-validation-offre/{choixId}")
    public String detail(@PathVariable Long choixId,Model model){
        chargerComparaison(choixId,model);
        model.addAttribute("form",new DecisionDirectionForm(choixId,"ACCEPTER",""));return "direction/detail-offre";
    }
    @GetMapping("/direction/validation-offres/{choixId}")
    public String detailOffreRoute(@PathVariable Long choixId,Model model){
        chargerComparaison(choixId,model);
        model.addAttribute("form",new DecisionDirectionForm(choixId,"ACCEPTER",""));return "direction/detail-offre";
    }
    @GetMapping("/direction/detail-validation-offre")
    public String detailAlias(@RequestParam Long choixId,Model model){
        chargerComparaison(choixId,model);
        model.addAttribute("form",new DecisionDirectionForm(choixId,"ACCEPTER",""));return "direction/detail-offre";
    }
    @PostMapping("/direction/validation-offres/{choixId}")
    public String decider(@PathVariable Long choixId,@Valid @ModelAttribute("form") DecisionDirectionForm form,
            BindingResult result,Principal principal,Model model,RedirectAttributes flash){
        if(!choixId.equals(form.choixOffreId())) result.rejectValue("choixOffreId","mismatch","Choix invalide.");
        if(result.hasErrors()){chargerComparaison(choixId,model);return "direction/detail-offre";}
        service.decider(principal.getName(),form);flash.addFlashAttribute("message","Décision " + form.decision() + " enregistrée.");return "redirect:/direction/validation-offres";
    }
}
