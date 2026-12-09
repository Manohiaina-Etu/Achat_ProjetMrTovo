package mg.entreprise.gestionachats.controller;
import java.security.Principal;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
@ControllerAdvice
public class NavigationModel {
    private final UtilisateurService users;
    public NavigationModel(UtilisateurService users) { this.users=users; }
    @ModelAttribute public void navigation(Principal principal,Model model) {
        if(principal!=null) {var u=users.courant(principal.getName());model.addAttribute("nomAffiche",u.getNom());model.addAttribute("roleAffiche",u.getRole().getLibelle());model.addAttribute("liensEcran",mg.entreprise.gestionachats.config.EcranRoutes.PAR_ROLE.getOrDefault(u.getRole().getCode(),java.util.Map.of()));}
    }
}
