package mg.entreprise.gestionachats.controller;

import mg.entreprise.gestionachats.service.ValidationAchatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/finance")
public class FinancePagesController {
    private final ValidationAchatsService validations;
    public FinancePagesController(ValidationAchatsService validations) { this.validations = validations; }

    @GetMapping("/validation-demandes")
    public String demandes(Model model) {
        model.addAttribute("demandes", validations.demandesAValider("FINANCE"));
        model.addAttribute("role", "Finance");
        return "finance/validation-demandes";
    }

    @GetMapping("/demandes/{code}")
    public String demande(@PathVariable String code, Model model) {
        remplirDemande(code, model);
        model.addAttribute("retour", "/finance/validation-demandes");
        model.addAttribute("role", "Finance");
        return "finance/detail-validation-demande";
    }

    @PostMapping("/demandes/{code}/decision")
    public String decision(@PathVariable String code, @RequestParam boolean accepte,
                           @RequestParam(required=false) String commentaire, RedirectAttributes flash) {
        try {
            validations.deciderMontant(code, "FINANCE", accepte, commentaire);
            flash.addFlashAttribute("succes", "Décision Finance enregistrée.");
        } catch (RuntimeException ex) { flash.addFlashAttribute("erreur", ex.getMessage()); }
        return "redirect:/finance/validation-demandes";
    }

    @GetMapping("/validation-offres")
    public String offres(@RequestParam(required=false) String id, Model model) {
        model.addAttribute("demandes", validations.demandesAvecOffres());
        if (id != null && !id.isBlank()) remplirOffres(id, model);
        model.addAttribute("demandeCode", id);
        model.addAttribute("role", "Finance");
        return "finance/validation-offres";
    }

    @PostMapping("/demandes/{code}/offre")
    public String choisirOffre(@PathVariable String code, @RequestParam Long offreId,
                               @RequestParam(required=false) String commentaire, RedirectAttributes flash) {
        try {
            validations.choisirOffre(code, offreId, "FINANCE", commentaire);
            flash.addFlashAttribute("succes", "Offre retenue et transmise à la Direction.");
        } catch (RuntimeException ex) { flash.addFlashAttribute("erreur", ex.getMessage()); }
        return "redirect:/finance/validation-offres?id=" + code;
    }

    private void remplirDemande(String code, Model model) {
        model.addAttribute("demande", validations.demande(code));
        model.addAttribute("lignes", validations.lignesDemande(code));
    }
    private void remplirOffres(String code, Model model) {
        remplirDemande(code, model);
        model.addAttribute("offres", validations.offres(code));
    }
}
