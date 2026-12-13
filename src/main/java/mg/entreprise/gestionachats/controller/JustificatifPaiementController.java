package mg.entreprise.gestionachats.controller;

import mg.entreprise.gestionachats.service.ComptabiliteService;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JustificatifPaiementController {
    private final ComptabiliteService comptabilite;

    public JustificatifPaiementController(ComptabiliteService comptabilite) {
        this.comptabilite = comptabilite;
    }

    @GetMapping({"/comptable/paiements/{id}/justificatif", "/direction/paiements/{id}/justificatif",
                 "/finance/paiements/{id}/justificatif"})
    public ResponseEntity<byte[]> telecharger(@PathVariable Long id) {
        var fichier = comptabilite.justificatif(id);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename((String) fichier.get("nom")).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body((byte[]) fichier.get("contenu"));
    }
}
