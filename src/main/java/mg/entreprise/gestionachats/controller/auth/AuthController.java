package mg.entreprise.gestionachats.controller.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
@Controller
public class AuthController {
    @GetMapping("/connexion") public String connexion() { return "auth/connexion"; }
    // Un forward de refus conserve la méthode HTTP de la requête initiale.
    @RequestMapping("/errors/403") public String interdit(jakarta.servlet.http.HttpServletResponse response) { response.setStatus(403); return "errors/403"; }
}
