package mg.entreprise.gestionachats.controller.demande;

import jakarta.validation.Valid;
import java.security.Principal;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import mg.entreprise.gestionachats.dto.demande.DemandeForm;
import mg.entreprise.gestionachats.dto.demande.DemandeLigneForm;
import mg.entreprise.gestionachats.repository.ConsultationRepository;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import mg.entreprise.gestionachats.service.demande.DemandeConsultationService;
import mg.entreprise.gestionachats.service.demande.DemandeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Écrans Demandeur; Direction délègue à ces mêmes traitements via son contrôleur. */
@Controller
@RequestMapping("/demandes")
public class DemandeController {
    private final DemandeService service;
    private final DemandeConsultationService query;
    private final ConsultationRepository consultations;
    private final UtilisateurService utilisateurs;

    public DemandeController(DemandeService service, DemandeConsultationService query,
                             ConsultationRepository consultations, UtilisateurService utilisateurs) {
        this.service = service;
        this.query = query;
        this.consultations = consultations;
        this.utilisateurs = utilisateurs;
    }

    @GetMapping
    public String liste(Principal principal, Model model) {
        model.addAttribute("demandes", query.accessibles(principal.getName()));
        model.addAttribute("achat", false);
        return "demande/liste";
    }

    private void references(Principal principal, Model model) {
        var utilisateur = utilisateurs.courant(principal.getName());
        model.addAttribute("articles", consultations.liste(
                "select id,nom from achats.articles where actif order by nom"));
        model.addAttribute("centres", consultations.liste(
                "select id,code,libelle,exercice from achats.centres_de_cout " +
                        "where actif and departement_id=? order by exercice desc,code",
                utilisateur.getDepartementId()));
        model.addAttribute("utilisateur", utilisateur);
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Principal principal, Model model) {
        var form = new DemandeForm();
        form.getLignes().add(new DemandeLigneForm());
        model.addAttribute("form", form);
        references(principal, model);
        return "demande/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("form") DemandeForm form, BindingResult errors,
                        Principal principal, Model model, RedirectAttributes flash) {
        if (!errors.hasErrors()) {
            try {
                String code = service.creer(principal.getName(), form);
                flash.addFlashAttribute("message", "Demande enregistrée avec ses lignes et son historique.");
                return "redirect:/demandes/" + code;
            } catch (BusinessRuleException exception) {
                errors.reject("metier", exception.getMessage());
            }
        }
        references(principal, model);
        return "demande/formulaire";
    }

    @GetMapping("/{code}")
    public String detail(@PathVariable String code, Principal principal, Model model) {
        var demande = query.detail(code, principal.getName());
        model.addAttribute("demande", demande);
        model.addAttribute("lignes", query.lignes(code));
        model.addAttribute("historique", query.historique((Long) demande.get("id")));
        model.addAttribute("piecesLiees", query.piecesLiees((Long) demande.get("id")));
        model.addAttribute("achat", false);
        model.addAttribute("retour", utilisateurs.courant(principal.getName()).getRole().getCode().equals("DIRECTION")
                ? "/direction/demandes" : "/demandes");
        return "demande/detail";
    }
}
