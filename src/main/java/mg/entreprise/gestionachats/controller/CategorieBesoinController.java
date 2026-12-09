package mg.entreprise.gestionachats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class CategorieBesoinController {
    @GetMapping("/categories-besoin")
    public String liste() { return "redirect:/referentiels/categories"; }
}
