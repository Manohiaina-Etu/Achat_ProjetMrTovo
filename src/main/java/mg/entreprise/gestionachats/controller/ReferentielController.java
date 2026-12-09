package mg.entreprise.gestionachats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import mg.entreprise.gestionachats.repository.referentiel.CategorieArticleRepository;
@Controller
public class ReferentielController {
    private final CategorieArticleRepository categories;
    public ReferentielController(CategorieArticleRepository categories) { this.categories=categories; }
    @GetMapping("/referentiels/categories") public String categories(Model model) {
        model.addAttribute("categories",categories.findAll());return "referentiels/categories";
    }
}
