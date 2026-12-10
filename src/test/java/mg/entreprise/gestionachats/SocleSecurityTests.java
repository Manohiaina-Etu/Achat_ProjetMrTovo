package mg.entreprise.gestionachats;

import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import mg.entreprise.gestionachats.config.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/** Authentification BCrypt et rendu MVC sur PostgreSQL réel, sans mock. */
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class SocleSecurityTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder encoder;
    @Autowired EntityManager em;
    String password;

    @BeforeEach void preparerComptesDeTest() {
        password=UUID.randomUUID().toString();
        jdbc.update("update achats.utilisateurs set mot_de_passe_hash=?",encoder.encode(password));
        em.clear();
    }

    @ParameterizedTest
    @CsvSource({
        "rakoto.jean,DEMANDEUR,/demandes,Demande achat",
        "rasoa.marie,SERVICE_ACHAT,/achats/demandes,Consulter fournisseur",
        "andry.hery,FINANCE,/finance/validation-demandes,Validation demande achat",
        "voahangy.lalao,COMPTABLE,/comptable/validation-demandes,Facture",
        "tiana.faly,MAGASIN,/magasin/bons-reception,Bon de réception",
        "hery.direction,DIRECTION,/direction/demandes,Demandes achats"
    })
    void connexionRedirectionSidebarAutorisationsEtDeconnexion(String login,String role,String accueil,String menu) throws Exception {
        var avant=new MockHttpSession();var ancienId=avant.getId();
        var result=mvc.perform(post("/connexion").session(avant).with(request -> {request.setRequestedSessionId(ancienId);request.setRequestedSessionIdValid(true);return request;}).with(csrf())
                .param("nomUtilisateur",login).param("password",password))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl(accueil)).andReturn();
        var session=(MockHttpSession)result.getRequest().getSession(false);
        assertNotEquals(ancienId,session.getId(),"Protection contre la fixation de session");
        var html=mvc.perform(get(accueil).session(session)).andExpect(status().isOk())
            .andExpect(content().string(containsString(menu))).andReturn().getResponse().getContentAsString();
        String nav=html.substring(html.indexOf("<nav"),html.indexOf("</nav>")+6);
        for(var other:RoleNavigation.ACCUEILS.entrySet())
            if(!other.getKey().equals(role)) assertFalse(nav.contains("href=\""+other.getValue()+"\""));
        assertFalse(html.contains("localStorage"));assertFalse(html.contains("FACTOR_PASSWORD"));
        mvc.perform(get("/").session(session)).andExpect(redirectedUrl(accueil));
        String interdit=role.equals("SERVICE_ACHAT")?"/finance/validation-demandes":"/achats/demandes";
        mvc.perform(get(interdit).session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/deconnexion").session(session).with(csrf()))
            .andExpect(redirectedUrl("/connexion?deconnecte"));
        assertTrue(session.isInvalid());
        mvc.perform(get(accueil)).andExpect(status().is3xxRedirection());
    }

    @Test void tousLesEcransDuFrontendSontAccessiblesAuBonRole() throws Exception {
        // Le détail Direction exige un choix en attente; la décision de démonstration
        // est retirée uniquement dans cette transaction de test, annulée ensuite.
        Long choixId=jdbc.queryForObject("select id from achats.choix_offres where actif order by id limit 1",Long.class);
        jdbc.update("delete from achats.decisions_direction where choix_offre_id=?",choixId);
        var logins=Map.of("DEMANDEUR","rakoto.jean","SERVICE_ACHAT","rasoa.marie","FINANCE","andry.hery",
            "COMPTABLE","voahangy.lalao","MAGASIN","tiana.faly","DIRECTION","hery.direction");
        int ecrans=0;
        for(var role:EcranRoutes.PAR_ROLE.entrySet())
            for(var route:role.getValue().values()) {
                String cible=route.replace("/demandes/detail","/demandes/DA-001").replace("/bons-commande/detail","/bons-commande/BC-001");
                if(cible.equals("/direction/detail-demande")) cible+="?demande=DA-001";
                if(cible.equals("/direction/detail-bc")) cible+="?commande=BC-001";
                if(cible.equals("/magasin/detail-bon-retour")) cible+="?code=RET-001";
                if(cible.equals("/direction/detail-facture")) cible+="?id="+jdbc.queryForObject("select id from achats.factures where code='FAC-001'",Long.class);
                if(cible.equals("/direction/detail-paiement")) cible+="?id="+jdbc.queryForObject("select id from achats.paiements where code='PAY-001'",Long.class);
                if(cible.equals("/direction/detail-validation-offre")) cible+="?choixId="+choixId;
                mvc.perform(get(cible).with(user(logins.get(role.getKey())).roles(role.getKey())))
                    .andExpect(status().isOk()).andExpect(content().string(containsString("AchatPro")));
                ecrans++;
            }
        assertEquals(40,ecrans);
        mvc.perform(get("/achats/demandes/DA-001/offres").with(user("rasoa.marie").roles("SERVICE_ACHAT"))).andExpect(status().isConflict());
    }

    @Test void receptionEtValidationRestentSansEcritureDev1() throws Exception {
        mvc.perform(post("/magasin/creer-bon-reception").with(user("tiana.faly").roles("MAGASIN")).with(csrf()))
            .andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/finance/validation-demandes").with(user("andry.hery").roles("FINANCE")).with(csrf()))
            .andExpect(status().isMethodNotAllowed());
    }

    @Test void motsDePasseInactifsNullEtCsrfSontControles() throws Exception {
        mvc.perform(get("/connexion")).andExpect(status().isOk());
        mvc.perform(post("/connexion").with(csrf()).param("nomUtilisateur","rakoto.jean").param("password","incorrect"))
            .andExpect(redirectedUrl("/connexion?erreur"));
        mvc.perform(post("/connexion").param("nomUtilisateur","rakoto.jean").param("password",password)).andExpect(status().isForbidden());
        jdbc.update("update achats.utilisateurs set actif=false where nom_utilisateur='rakoto.jean'");em.clear();
        mvc.perform(post("/connexion").with(csrf()).param("nomUtilisateur","rakoto.jean").param("password",password)).andExpect(redirectedUrl("/connexion?erreur"));
        jdbc.update("update achats.utilisateurs set actif=true,mot_de_passe_hash=null where nom_utilisateur='rakoto.jean'");em.clear();
        mvc.perform(post("/connexion").with(csrf()).param("nomUtilisateur","rakoto.jean").param("password",password)).andExpect(redirectedUrl("/connexion?erreur"));
        mvc.perform(get("/page-inexistante").with(user("rakoto.jean").roles("DEMANDEUR"))).andExpect(status().isNotFound());
    }

    @Test void initialisationOptInEncodeEtPreserveLesMotsDePasseExistants() throws Exception {
        jdbc.update("update achats.utilisateurs set mot_de_passe_hash=null where code='USR-012'");
        String secret=UUID.randomUUID().toString();
        var init=new InitialisationMotsDePasse(jdbc,encoder,new MockEnvironment().withProperty("INIT_PASSWORD_USR_012",secret));
        init.run();
        String hash=jdbc.queryForObject("select mot_de_passe_hash from achats.utilisateurs where code='USR-012'",String.class);
        assertTrue(encoder.matches(secret,hash));assertNotEquals(secret,hash);
        init.run();
        assertEquals(hash,jdbc.queryForObject("select mot_de_passe_hash from achats.utilisateurs where code='USR-012'",String.class));
        assertTrue(encoder.matches(password,jdbc.queryForObject("select mot_de_passe_hash from achats.utilisateurs where code='USR-ACH-001'",String.class)));
    }

    @Test void page403AccepteLaMethodeDuForwardSansLaTransformerEn405() throws Exception {
        mvc.perform(post("/errors/403").with(user("rakoto.jean").roles("DEMANDEUR")).with(csrf()))
            .andExpect(status().isForbidden()).andExpect(content().string(containsString("Accès interdit")));
        mvc.perform(put("/errors/403").with(user("rakoto.jean").roles("DEMANDEUR")).with(csrf()))
            .andExpect(status().isForbidden());
    }
}
