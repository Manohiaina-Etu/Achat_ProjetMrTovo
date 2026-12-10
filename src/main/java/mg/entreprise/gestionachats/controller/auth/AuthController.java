package mg.entreprise.gestionachats.controller.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
@Controller
public class AuthController {
    @GetMapping("/connexion") public String connexion() { return "auth/connexion"; }
    // Spring Security forwards the original request to the configured access-denied page.
    // Accept every HTTP method so a rejected POST does not become a secondary 405.
    @RequestMapping("/errors/403")
    public String interdit(jakarta.servlet.http.HttpServletResponse response) {
        response.setStatus(403);
        return "errors/403";
    }
}
