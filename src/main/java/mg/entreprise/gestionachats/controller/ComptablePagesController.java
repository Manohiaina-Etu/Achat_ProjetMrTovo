package mg.entreprise.gestionachats.controller;

import mg.entreprise.gestionachats.service.ComptabiliteService;
import mg.entreprise.gestionachats.service.ValidationAchatsService;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.security.Principal;

@Controller
@RequestMapping("/comptable")
public class ComptablePagesController {
    private final ComptabiliteService comptabilite;
    private final ValidationAchatsService validations;
    private final JdbcTemplate jdbc;
    private final UtilisateurService utilisateurs;

    public ComptablePagesController(ComptabiliteService comptabilite, ValidationAchatsService validations,
                                    JdbcTemplate jdbc, UtilisateurService utilisateurs) {
        this.comptabilite = comptabilite; this.validations = validations; this.jdbc = jdbc; this.utilisateurs = utilisateurs;
    }

    @GetMapping("/validation-demandes") public String demandes(Model model) {
        model.addAttribute("demandes", validations.demandesAValider("COMPTABLE")); return "comptable/validation-demandes";
    }
    @GetMapping("/demandes/{code}") public String demande(@PathVariable String code, Model model) {
        remplirDemande(validations.demandePourRole(code, "COMPTABLE"), code, model);
        model.addAttribute("retour", "/comptable/validation-demandes"); return "comptable/detail-validation-demande";
    }
    @GetMapping("/validation-demandes/{id}") public String demandeParId(@PathVariable Long id, Model model) {
        var demande = validations.demandePourValidation(id, "COMPTABLE");
        String code = demande.get("code").toString();
        remplirDemande(demande, code, model);
        model.addAttribute("retour", "/comptable/validation-demandes"); return "comptable/detail-validation-demande";
    }
    @PostMapping("/demandes/{code}/decision") public String decision(@PathVariable String code, @RequestParam boolean accepte,
            @RequestParam(required=false) String commentaire, Principal principal, RedirectAttributes flash) {
        try { validations.deciderMontant(code,"COMPTABLE",principal.getName(),accepte,commentaire); flash.addFlashAttribute("succes","Décision Comptable enregistrée."); }
        catch(RuntimeException ex) { flash.addFlashAttribute("erreur",ex.getMessage()); }
        return "redirect:/comptable/validation-demandes";
    }
    @GetMapping("/validation-offres") public String offres(@RequestParam(required=false) String id, Model model) {
        model.addAttribute("demandes",validations.demandesAvecOffres());
        if(id!=null && !id.isBlank()) { model.addAttribute("demande",validations.demande(id)); model.addAttribute("lignes",validations.lignesDemande(id)); var offres = validations.offres(id); model.addAttribute("offres", offres);
        model.addAttribute("comparaison", validations.comparaison(id, offres)); model.addAttribute("choixActif",validations.choixOffreActif(id)); }
        model.addAttribute("demandeCode",id); return "comptable/validation-offres";
    }
    @PostMapping("/demandes/{code}/offre") public String choisirOffre(@PathVariable String code,@RequestParam Long offreId,
            @RequestParam(required=false) String commentaire,Principal principal,RedirectAttributes flash) {
        try { validations.choisirOffre(code,offreId,"COMPTABLE",principal.getName(),commentaire); flash.addFlashAttribute("succes","Offre retenue et transmise à la Direction."); }
        catch(RuntimeException ex) { flash.addFlashAttribute("erreur",ex.getMessage()); }
        return "redirect:/comptable/validation-offres?id="+code;
    }

    @GetMapping("/factures") public String factures(Model model) { model.addAttribute("factures",comptabilite.factures()); model.addAttribute("avoirs",comptabilite.avoirs()); return "comptable/factures"; }
    @GetMapping("/factures/nouvelle") public String nouvelleFacture(@RequestParam(required=false) Long commandeId,Model model) {
        model.addAttribute("commandes",comptabilite.commandesFacturables()); model.addAttribute("commandeId",commandeId);
        model.addAttribute("lignes",commandeId==null?List.of():comptabilite.lignesFacturables(commandeId)); return "comptable/ajouter-facture";
    }
    @PostMapping("/factures") public String creerFacture(@RequestParam Long commandeId,@RequestParam LocalDate dateFacture,
            @RequestParam(required=false) String commentaire,@RequestParam(required=false) List<Long> receptionLigneIds,
            @RequestParam(required=false) List<BigDecimal> quantites,RedirectAttributes flash) {
        try { String code=comptabilite.creerFacture(commandeId,dateFacture,commentaire,receptionLigneIds,quantites);
            flash.addFlashAttribute("succes","Facture "+code+" créée."); return "redirect:/comptable/factures"; }
        catch(RuntimeException ex) { flash.addFlashAttribute("erreur",ex.getMessage()); return "redirect:/comptable/factures/nouvelle?commandeId="+commandeId; }
    }
    @GetMapping("/factures/{id}") public String detailFacture(@PathVariable Long id,Model model) {
        model.addAttribute("facture",comptabilite.facture(id)); model.addAttribute("lignes",comptabilite.lignesFacture(id));
        model.addAttribute("receptions",comptabilite.receptionsFacture(id)); return "comptable/detail-facture";
    }
    @GetMapping("/avoirs/nouveau") public String nouvelAvoir(@RequestParam(required=false) Long factureId,
            @RequestParam(required=false) Long bonRetourId, Model model) {
        model.addAttribute("factures",comptabilite.facturesPourAvoir()); model.addAttribute("factureId",factureId);
        model.addAttribute("facture", factureId == null ? null : comptabilite.facture(factureId));
        model.addAttribute("bonRetourId", bonRetourId);
        model.addAttribute("lignes", factureId == null ? List.of()
                : comptabilite.lignesPourAvoir(factureId, bonRetourId));
        model.addAttribute("retours",factureId==null?List.of():jdbc.queryForList("select brt.id,brt.code,br.code as reception from achats.bons_retour brt join achats.bons_reception br on br.id=brt.bon_reception_id join achats.factures f on f.bon_commande_id=br.bon_commande_id where f.id=? and brt.statut in ('VALIDE','EFFECTUE')",factureId));
        return "comptable/ajouter-avoir";
    }
    @PostMapping("/avoirs") public String creerAvoir(@RequestParam Long factureId,@RequestParam LocalDate dateAvoir,
            @RequestParam String motif,@RequestParam(required=false) String commentaire,@RequestParam(required=false) Long bonRetourId,
            @RequestParam(required=false) List<Long> factureLigneIds,@RequestParam(required=false) List<BigDecimal> quantites,Principal principal,RedirectAttributes flash) {
        try { Long user=utilisateurs.courant(principal.getName()).getId();
            String code=comptabilite.creerAvoir(factureId,dateAvoir,motif,commentaire,bonRetourId,factureLigneIds,quantites,user);
            flash.addFlashAttribute("succes","Avoir "+code+" créé en attente de validation."); return "redirect:/comptable/factures"; }
        catch(RuntimeException ex) { flash.addFlashAttribute("erreur",ex.getMessage()); return "redirect:/comptable/avoirs/nouveau?factureId="+factureId; }
    }
    @GetMapping("/paiements") public String paiements(Model model) { model.addAttribute("paiements",comptabilite.paiements()); return "comptable/paiements"; }
    @GetMapping("/paiements/nouveau") public String nouveauPaiement(Model model) { model.addAttribute("factures",comptabilite.factures()); return "comptable/ajouter-paiement"; }
    @PostMapping("/paiements") public String creerPaiement(@RequestParam Long factureId,@RequestParam LocalDate datePaiement,
            @RequestParam String modePaiement,@RequestParam(required=false) String referenceTransaction,@RequestParam BigDecimal montantPaye,
            @RequestParam(required=false) String justificatif,
            @RequestParam(required=false) org.springframework.web.multipart.MultipartFile fichierJustificatif,
            @RequestParam(required=false) String commentaire,Principal principal,RedirectAttributes flash) {
        try { Long user=utilisateurs.courant(principal.getName()).getId();
            comptabilite.enregistrerPaiementAvecJustificatif(factureId,datePaiement,modePaiement,referenceTransaction,
                    montantPaye,justificatif,commentaire,user,fichierJustificatif);
            flash.addFlashAttribute("succes","Paiement enregistré en attente de validation."); return "redirect:/comptable/paiements"; }
        catch(RuntimeException ex) { flash.addFlashAttribute("erreur",ex.getMessage()); return "redirect:/comptable/paiements/nouveau"; }
    }
    @GetMapping("/paiements/{id}") public String detailPaiement(@PathVariable Long id,Model model) {
        model.addAttribute("justificatifDisponible",comptabilite.aUnJustificatif(id));
        model.addAttribute("paiement",comptabilite.paiement(id)); return "comptable/detail-paiement";
    }

    private void remplirDemande(java.util.Map<String,Object> demande, String code, Model model) {
        model.addAttribute("demande",demande);
        model.addAttribute("lignes",validations.lignesDemande(code));
    }
}
