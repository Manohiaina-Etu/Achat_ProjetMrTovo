package mg.entreprise.gestionachats.controller.notification;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class NotificationController {
    @GetMapping({"/notifications"})
    public String ecran0() { return "notification/liste"; }
}
