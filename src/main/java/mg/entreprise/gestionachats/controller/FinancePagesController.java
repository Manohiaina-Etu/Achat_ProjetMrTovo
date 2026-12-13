package mg.entreprise.gestionachats.controller;

import mg.entreprise.gestionachats.service.ValidationAchatsService;
import mg.entreprise.gestionachats.service.ComptabiliteService;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/finance")
public class FinancePagesController {
    private final ValidationAchatsService validations;
    private final ComptabiliteService comptabilite;
    private final UtilisateurService utilisateurs;
    public FinancePagesController(ValidationAchatsService validations, ComptabiliteService comptabilite,
                                  UtilisateurService utilisateurs) {
        this.validations = validations; this.comptabilite = comptabilite; this.utilisateurs = utilisateurs;
    }

    @GetMapping("/validations-comptables")
    public String validationsComptables(Model model) {
        model.addAttribute("avoirs", comptabilite.avoirsAValider());
        model.addAttribute("paiements", comptabilite.paiementsAValider());
        return "finance/validations-comptables";
    }

    @PostMapping("/avoirs/{id}/decision")
    public String decisionAvoir(@PathVariable Long id, @RequestParam boolean accepte,
                                @RequestParam(required=false) String commentaire, Principal principal,
                                RedirectAttributes flash) {
        try {
            if (!accepte && (commentaire == null || commentaire.isBlank()))
                throw new IllegalArgumentException("Un motif est obligatoire pour refuser un avoir.");
            comptabilite.deciderAvoir(id, utilisateurs.courant(principal.getName()).getId(), accepte, commentaire);
            flash.addFlashAttribute("succes", accepte ? "Avoir validé." : "Avoir refusé.");
        } catch (RuntimeException ex) { flash.addFlashAttribute("erreur", ex.getMessage()); }
        return "redirect:/finance/validations-comptables";
    }

    @PostMapping("/paiements/{id}/decision")
    public String decisionPaiement(@PathVariable Long id, @RequestParam boolean accepte,
                                   @RequestParam(required=false) String commentaire, Principal principal,
                                   RedirectAttributes flash) {
        try {
            if (!accepte && (commentaire == null || commentaire.isBlank()))
                throw new IllegalArgumentException("Un motif est obligatoire pour refuser un paiement.");
            comptabilite.deciderPaiement(id, utilisateurs.courant(principal.getName()).getId(), accepte, commentaire);
            flash.addFlashAttribute("succes", accepte ? "Paiement validé." : "Paiement refusé.");
        } catch (RuntimeException ex) { flash.addFlashAttribute("erreur", ex.getMessage()); }
        return "redirect:/finance/validations-comptables";
    }

    @GetMapping("/validation-demandes")
    public String demandes(Model model) {
        model.addAttribute("demandes", validations.demandesAValider("FINANCE"));
        model.addAttribute("role", "Finance");
        return "finance/validation-demandes";
    }

    @GetMapping("/demandes/{code}")
    public String demande(@PathVariable String code, Model model) {
        remplirDemande(validations.demandePourRole(code, "FINANCE"), code, model);
        model.addAttribute("retour", "/finance/validation-demandes");
        model.addAttribute("role", "Finance");
        return "finance/detail-validation-demande";
    }

    @GetMapping("/validation-demandes/{id}")
    public String demandeParId(@PathVariable Long id, Model model) {
        var demande = validations.demandePourValidation(id, "FINANCE");
        String code = demande.get("code").toString();
        remplirDemande(demande, code, model);
        model.addAttribute("retour", "/finance/validation-demandes");
        model.addAttribute("role", "Finance");
        return "finance/detail-validation-demande";
    }

    @PostMapping("/demandes/{code}/decision")
    public String decision(@PathVariable String code, @RequestParam boolean accepte,
                           @RequestParam(required=false) String commentaire, Principal principal, RedirectAttributes flash) {
        try {
            validations.deciderMontant(code, "FINANCE", principal.getName(), accepte, commentaire);
            flash.addFlashAttribute("succes", "Décision Finance enregistrée.");
        } catch (RuntimeException ex) { flash.addFlashAttribute("erreur", ex.getMessage()); }
        return "redirect:/finance/validation-demandes";
    }

    @GetMapping("/validation-offres")
    public String offres(@RequestParam(required=false) String id, Model model) {
        model.addAttribute("demandes", validations.demandesAvecOffres());
        if (id != null && !id.isBlank()) remplirOffres(id, model);
        if (id != null && !id.isBlank()) model.addAttribute("choixActif", validations.choixOffreActif(id));
        model.addAttribute("demandeCode", id);
        model.addAttribute("role", "Finance");
        return "finance/validation-offres";
    }

    @PostMapping("/demandes/{code}/offre")
    public String choisirOffre(@PathVariable String code, @RequestParam Long offreId,
                               @RequestParam(required=false) String commentaire, Principal principal, RedirectAttributes flash) {
        try {
            validations.choisirOffre(code, offreId, "FINANCE", principal.getName(), commentaire);
            flash.addFlashAttribute("succes", "Offre retenue et transmise à la Direction.");
        } catch (RuntimeException ex) { flash.addFlashAttribute("erreur", ex.getMessage()); }
        return "redirect:/finance/validation-offres?id=" + code;
    }

    private void remplirDemande(String code, Model model) {
        remplirDemande(validations.demande(code), code, model);
    }
    private void remplirDemande(java.util.Map<String, Object> demande, String code, Model model) {
        model.addAttribute("demande", demande);
        model.addAttribute("lignes", validations.lignesDemande(code));
    }
    private void remplirOffres(String code, Model model) {
        remplirDemande(code, model);
        var offres = validations.offres(code); model.addAttribute("offres", offres);
        model.addAttribute("comparaison", validations.comparaison(code, offres));
    }
}
