package mg.entreprise.gestionachats.controller.direction;

import mg.entreprise.gestionachats.service.direction.DecisionDirectionServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/** Consultations Direction distinctes des écrans Demandeur délégués à Dev 1. */
@Controller
public class DirectionConsultationController {
    @GetMapping("/direction/paiements.html")
    public String ancienneListePaiements() { return "redirect:/direction/paiements"; }

    @GetMapping("/direction/bons-reception.html")
    public String ancienneListeReceptions() { return "redirect:/direction/bons-reception"; }

    private final DecisionDirectionServiceImpl service;
    public DirectionConsultationController(DecisionDirectionServiceImpl service){this.service=service;}

    @GetMapping("/direction/factures") public String factures(Model model){model.addAttribute("factures",service.factures());return "direction/factures";}
    @GetMapping("/direction/factures/{id}") public String facture(@PathVariable Long id,Model model){chargerFacture(id,model);return "direction/detail-facture";}
    @GetMapping("/direction/detail-facture") public String factureAlias(@RequestParam Long id,Model model){chargerFacture(id,model);return "direction/detail-facture";}
    private void chargerFacture(Long id,Model model){model.addAttribute("facture",service.facture(id));model.addAttribute("lignes",service.lignesFacture(id));}

    @GetMapping("/direction/paiements") public String paiements(Model model){model.addAttribute("paiements",service.paiements());return "direction/paiements";}
    @GetMapping("/direction/paiements/{id}") public String paiement(@PathVariable Long id,Model model){model.addAttribute("paiement",service.paiement(id));return "direction/detail-paiement";}
    @GetMapping("/direction/detail-paiement") public String paiementAlias(@RequestParam Long id,Model model){model.addAttribute("paiement",service.paiement(id));return "direction/detail-paiement";}
}
