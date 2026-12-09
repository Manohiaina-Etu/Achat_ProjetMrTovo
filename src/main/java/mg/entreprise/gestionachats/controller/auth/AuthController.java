package mg.entreprise.gestionachats.controller.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class AuthController {
    @GetMapping("/connexion") public String connexion() { return "auth/connexion"; }
    @GetMapping("/errors/403") public String interdit(jakarta.servlet.http.HttpServletResponse response) { response.setStatus(403); return "errors/403"; }
}
