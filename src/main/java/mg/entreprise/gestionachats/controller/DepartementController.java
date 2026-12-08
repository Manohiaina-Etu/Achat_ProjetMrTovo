package mg.entreprise.gestionachats.controller;

import jakarta.validation.Valid;
import mg.entreprise.gestionachats.entity.Departement;
import mg.entreprise.gestionachats.service.DepartementService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departements")
public class DepartementController {

    private final DepartementService departementService;

    public DepartementController(DepartementService departementService) {
        this.departementService = departementService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("departements", departementService.obtenirTous());
        return "departements/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("departement", new Departement());
        model.addAttribute("titre", "Nouveau département");
        return "departements/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("departement", trouverDepartement(id));
        model.addAttribute("titre", "Modifier le département");
        return "departements/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("departement") Departement departement,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("titre", departement.getId() == null
                    ? "Nouveau département" : "Modifier le département");
            return "departements/formulaire";
        }
        departementService.enregistrer(departement);
        redirectAttributes.addFlashAttribute("message", "Département enregistré.");
        return "redirect:/departements";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        trouverDepartement(id);
        departementService.supprimer(id);
        redirectAttributes.addFlashAttribute("message", "Département supprimé.");
        return "redirect:/departements";
    }

    private Departement trouverDepartement(Long id) {
        return departementService.obtenirParId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
