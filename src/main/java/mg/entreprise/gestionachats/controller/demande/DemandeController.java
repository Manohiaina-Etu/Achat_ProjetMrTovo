package mg.entreprise.gestionachats.controller.demande;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Écrans du module Demandeur; la Direction est servie par son contrôleur dédié. */
@Controller
public class DemandeController {
    @GetMapping("/demandes") public String liste(){return "demande/liste";}
    @GetMapping("/demandes/nouvelle") public String nouvelle(){return "demande/formulaire";}
    @GetMapping("/demandes/{code}") public String detail(){return "demande/detail";}
}
