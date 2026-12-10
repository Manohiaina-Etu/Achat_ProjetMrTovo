package mg.entreprise.gestionachats.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import mg.entreprise.gestionachats.entity.paiement.Paiement;
import mg.entreprise.gestionachats.service.ComptabiliteService;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.security.Principal;

@RestController
@RequestMapping("/api/comptabilite")
public class ComptabiliteController {
    private final ComptabiliteService service;
    private final UtilisateurService utilisateurs;
    public ComptabiliteController(ComptabiliteService service, UtilisateurService utilisateurs) {
        this.service = service; this.utilisateurs = utilisateurs;
    }

    @GetMapping("/factures") public List<Map<String,Object>> factures() { return service.factures(); }
    @GetMapping("/factures/{id}") public Map<String,Object> facture(@PathVariable Long id) {
        try { return service.facture(id); } catch (Exception e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Facture introuvable"); }
    }
    @GetMapping("/avoirs") public List<Map<String,Object>> avoirs() { return service.avoirs(); }
    @GetMapping("/paiements") public List<Map<String,Object>> paiements() { return service.paiements(); }

    @PostMapping("/paiements")
    public ResponseEntity<Paiement> creerPaiement(@Valid @RequestBody PaiementRequest body, Principal principal) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.enregistrerPaiement(
                    body.factureId(), body.datePaiement(), body.modePaiement(), body.referenceTransaction(),
                    body.montantPaye(), body.justificatif(), body.commentaire(),
                    utilisateurs.courant(principal.getName()).getId()));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    public record PaiementRequest(@NotNull Long factureId, @NotNull LocalDate datePaiement,
                                  @NotNull String modePaiement, @Size(max=120) String referenceTransaction,
                                  @NotNull @DecimalMin("0.01") BigDecimal montantPaye,
                                  String justificatif, String commentaire) {}
}
