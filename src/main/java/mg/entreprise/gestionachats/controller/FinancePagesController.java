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
        model.addAttribute("factures", comptabilite.facturesAValiderFinance());
        model.addAttribute("facturesAutorisables", comptabilite.facturesAutorisables());
        return "finance/validations-comptables";
    }

    @GetMapping("/factures")
    public String factures(@RequestParam(required=false) String statut, Model model) {
        model.addAttribute("factures", comptabilite.facturesFinance(statut));
        model.addAttribute("statutFiltre", statut);
        return "finance/factures";
    }

    @GetMapping("/factures/{id}")
    public String detailFacture(@PathVariable Long id, Model model) {
        var facture = comptabilite.facture(id);
        model.addAttribute("facture", facture);
        model.addAttribute("lignes", comptabilite.lignesFacture(id));
        model.addAttribute("receptions", comptabilite.receptionsFacture(id));
        model.addAttribute("paiements", comptabilite.paiementsFacture(id));
        model.addAttribute("historiqueFacture", comptabilite.historiqueFacture(id));
        return "finance/detail-facture";
    }

    @GetMapping("/paiements")
    public String paiements(Model model) {
        model.addAttribute("paiements", comptabilite.paiementsFinance());
        return "finance/paiements";
    }

    @GetMapping("/paiements/{id}")
    public String detailPaiement(@PathVariable Long id, Model model) {
        model.addAttribute("paiement", comptabilite.paiement(id));
        model.addAttribute("justificatifDisponible", comptabilite.aUnJustificatif(id));
        return "finance/detail-paiement";
    }

    @GetMapping("/factures/{id}/paiement")
    public String formulairePaiement(@PathVariable Long id, Model model) {
        model.addAttribute("facture", comptabilite.facturePayableFinance(id));
        return "finance/ajouter-paiement";
    }

    @PostMapping("/factures/{id}/decision")
    public String decisionFacture(@PathVariable Long id, @RequestParam boolean autoriser,
                                  @RequestParam(required=false) String commentaire, Principal principal,
                                  RedirectAttributes flash) {
        try {
            comptabilite.deciderFactureFinance(id, utilisateurs.courant(principal.getName()).getId(), autoriser, commentaire);
            flash.addFlashAttribute("succes", autoriser ? "Paiement autorisé pour cette facture." : "Paiement refusé pour cette facture.");
        } catch (RuntimeException ex) { flash.addFlashAttribute("erreur", ex.getMessage()); }
        return "redirect:/finance/validations-comptables";
    }

    @PostMapping("/factures/{id}/paiement")
    public String effectuerPaiement(@PathVariable Long id, @RequestParam java.time.LocalDate datePaiement,
                                    @RequestParam String modePaiement, @RequestParam(required=false) String referenceTransaction,
                                    @RequestParam java.math.BigDecimal montantPaye, @RequestParam(required=false) String justificatif,
                                    @RequestParam(required=false) org.springframework.web.multipart.MultipartFile fichierJustificatif,
                                    @RequestParam(required=false) String commentaire, Principal principal, RedirectAttributes flash) {
        try {
            Long userId = utilisateurs.courant(principal.getName()).getId();
            comptabilite.enregistrerPaiementAvecJustificatif(id, datePaiement, modePaiement, referenceTransaction,
                    montantPaye, justificatif, commentaire, userId, fichierJustificatif);
            flash.addFlashAttribute("succes", "Paiement effectué et transmis au Comptable pour comptabilisation.");
            return "redirect:/finance/validations-comptables";
        } catch (RuntimeException ex) {
            flash.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/finance/factures/" + id + "/paiement";
        }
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
        model.addAttribute("demandes", validations.demandesAvecOffres("FINANCE"));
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
