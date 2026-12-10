package mg.entreprise.gestionachats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;
import mg.entreprise.gestionachats.config.RoleNavigation;
@Controller
public class HomeController {
    @GetMapping("/") public String home(Authentication auth) { return "redirect:"+RoleNavigation.accueil(auth); }
}
