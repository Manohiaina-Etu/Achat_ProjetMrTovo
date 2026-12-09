package mg.entreprise.gestionachats.controller.stock;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Routes de présentation du socle ; aucune opération métier. */
@Controller
public class StockController {
    @GetMapping({"/magasin/stocks"})
    public String ecran0() { return "stock/liste"; }
}
