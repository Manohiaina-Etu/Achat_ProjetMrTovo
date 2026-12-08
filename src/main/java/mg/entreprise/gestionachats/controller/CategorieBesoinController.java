package mg.entreprise.gestionachats.controller;

import jakarta.validation.Valid;
import mg.entreprise.gestionachats.entity.CategorieBesoin;
import mg.entreprise.gestionachats.service.CategorieBesoinService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories-besoin")
public class CategorieBesoinController {

    private final CategorieBesoinService categorieBesoinService;

    public CategorieBesoinController(CategorieBesoinService categorieBesoinService) {
        this.categorieBesoinService = categorieBesoinService;
    }

    @GetMapping
    public String afficher(Model model) {
        model.addAttribute("categories", categorieBesoinService.obtenirToutes());
        return "categories-besoin/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("categorie", new CategorieBesoin("", ""));
        model.addAttribute("titre", "Nouvelle catégorie");
        return "categories-besoin/formulaire";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("categorie", trouverCategorie(id));
        model.addAttribute("titre", "Modifier la catégorie");
        return "categories-besoin/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("categorie") CategorieBesoin categorie,
                        BindingResult bindingResult,
                        Model model,
                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("titre", categorie.getId() == null ? "Nouvelle catégorie" : "Modifier la catégorie");
            return "categories-besoin/formulaire";
        }

        categorieBesoinService.enregistrer(categorie);
        redirectAttributes.addFlashAttribute("message", "Catégorie enregistrée.");
        return "redirect:/categories-besoin";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        trouverCategorie(id);
        categorieBesoinService.supprimer(id);
        redirectAttributes.addFlashAttribute("message", "Catégorie supprimée.");
        return "redirect:/categories-besoin";
    }

    private CategorieBesoin trouverCategorie(Long id) {
        return categorieBesoinService.obtenirParId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
