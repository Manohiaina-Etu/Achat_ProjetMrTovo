package mg.entreprise.gestionachats.config;

import java.util.*;
import org.springframework.security.core.Authentication;
public final class RoleNavigation {
    private RoleNavigation() {}
    public static final Map<String,String> ACCUEILS=Map.of("DEMANDEUR","/demandes","SERVICE_ACHAT","/achats/demandes","FINANCE","/finance/validation-demandes","COMPTABLE","/comptable/validation-demandes","MAGASIN","/magasin/bons-reception","DIRECTION","/direction/demandes");
    public static String accueil(Authentication auth) {
        return auth.getAuthorities().stream().map(a -> a.getAuthority().replaceFirst("^ROLE_", "")).filter(ACCUEILS::containsKey).findFirst().map(ACCUEILS::get).orElse("/connexion");
    }
}
