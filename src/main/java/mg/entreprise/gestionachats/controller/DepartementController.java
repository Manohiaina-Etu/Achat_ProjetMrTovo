package mg.entreprise.gestionachats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import mg.entreprise.gestionachats.repository.DepartementRepository;
@Controller
public class DepartementController {
    private final DepartementRepository departements;
    public DepartementController(DepartementRepository departements) { this.departements=departements; }
    @GetMapping("/departements") public String liste(Model model) {
        model.addAttribute("departements",departements.findAll()); return "referentiels/departements";
    }
}
