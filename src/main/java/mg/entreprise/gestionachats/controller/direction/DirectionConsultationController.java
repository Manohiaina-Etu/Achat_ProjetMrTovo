package mg.entreprise.gestionachats.controller.direction;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import mg.entreprise.gestionachats.dto.demande.DemandeForm;
import mg.entreprise.gestionachats.dto.demande.DemandeLigneForm;
import mg.entreprise.gestionachats.service.demande.DemandeService;
import mg.entreprise.gestionachats.service.direction.DecisionDirectionServiceImpl;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages Direction en lecture seule; la création de demande délègue au service propriétaire Dev 1. */
@Controller
public class DirectionConsultationController {
    private final DecisionDirectionServiceImpl service;
    private final ObjectProvider<DemandeService> demandeService;
    public DirectionConsultationController(DecisionDirectionServiceImpl service,ObjectProvider<DemandeService> demandeService){this.service=service;this.demandeService=demandeService;}

    @GetMapping("/direction/demandes") public String demandes(Model model){model.addAttribute("demandes",service.demandes());return "direction/demandes";}
    @GetMapping("/direction/demandes/{id}") public String demande(@PathVariable Long id,Model model){chargerDemande(id,model);return "direction/detail-demande";}
    @GetMapping("/direction/detail-demande") public String demandeAlias(@RequestParam Long id,Model model){chargerDemande(id,model);return "direction/detail-demande";}
    private void chargerDemande(Long id,Model model){model.addAttribute("demande",service.demande(id));model.addAttribute("lignes",service.lignesDemande(id));model.addAttribute("historique",service.historiqueDemande(id));model.addAttribute("validations",service.validationsDemande(id));}

    @GetMapping("/direction/ajouter-demande") public String formulaireDemande(Principal principal,Model model){var f=new DemandeForm();f.setDateSouhaitee(LocalDate.now());var l=new DemandeLigneForm();l.setQuantite(BigDecimal.ONE);f.setLignes(java.util.List.of(l));chargerFormulaire(principal.getName(),f,model);return "direction/nouvelle-demande";}
    @PostMapping("/direction/ajouter-demande") public String creerDemande(@Valid @ModelAttribute("form") DemandeForm form,BindingResult result,Principal principal,Model model,RedirectAttributes flash){
        if(result.hasErrors()){chargerFormulaire(principal.getName(),form,model);return "direction/nouvelle-demande";}
        var owner=demandeService.getIfAvailable();if(owner==null)throw new BusinessRuleException("Le service de création des demandes Dev 1 n’est pas encore connecté.");
        String code=owner.creer(principal.getName(),form);flash.addFlashAttribute("message","Demande " + code + " créée.");return "redirect:/direction/demandes";
    }
    private void chargerFormulaire(String login,DemandeForm form,Model model){Long dep=service.departementUtilisateur(login);model.addAttribute("form",form);model.addAttribute("articles",service.articlesActifs());model.addAttribute("centres",service.centresCoutActifs(dep));}

    @GetMapping("/direction/bons-commande") public String commandes(Model model){model.addAttribute("commandes",service.commandes());return "direction/bons-commande";}
    @GetMapping("/direction/bons-commande/{id}") public String commande(@PathVariable Long id,Model model){chargerCommande(id,model);return "direction/detail-bc";}
    @GetMapping("/direction/detail-bc") public String commandeAlias(@RequestParam Long id,Model model){chargerCommande(id,model);return "direction/detail-bc";}
    private void chargerCommande(Long id,Model model){model.addAttribute("commande",service.commande(id));model.addAttribute("lignes",service.lignesCommande(id));}

    @GetMapping("/direction/factures") public String factures(Model model){model.addAttribute("factures",service.factures());return "direction/factures";}
    @GetMapping("/direction/factures/{id}") public String facture(@PathVariable Long id,Model model){chargerFacture(id,model);return "direction/detail-facture";}
    @GetMapping("/direction/detail-facture") public String factureAlias(@RequestParam Long id,Model model){chargerFacture(id,model);return "direction/detail-facture";}
    private void chargerFacture(Long id,Model model){model.addAttribute("facture",service.facture(id));model.addAttribute("lignes",service.lignesFacture(id));}

    @GetMapping("/direction/paiements") public String paiements(Model model){model.addAttribute("paiements",service.paiements());return "direction/paiements";}
    @GetMapping("/direction/paiements/{id}") public String paiement(@PathVariable Long id,Model model){model.addAttribute("paiement",service.paiement(id));return "direction/detail-paiement";}
    @GetMapping("/direction/detail-paiement") public String paiementAlias(@RequestParam Long id,Model model){model.addAttribute("paiement",service.paiement(id));return "direction/detail-paiement";}
}
