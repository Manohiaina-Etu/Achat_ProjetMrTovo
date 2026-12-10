package mg.entreprise.gestionachats.controller.notification;

import java.security.Principal;
import mg.entreprise.gestionachats.service.notification.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class NotificationController {
    private final NotificationService notifications;
    public NotificationController(NotificationService notifications){this.notifications=notifications;}
    @GetMapping("/notifications") public String liste(Principal principal,Model model){model.addAttribute("notifications",notifications.consulter(principal.getName()));return "notification/liste";}
}
