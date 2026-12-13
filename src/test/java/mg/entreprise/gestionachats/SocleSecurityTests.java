package mg.entreprise.gestionachats;

import java.util.*;
import java.math.BigDecimal;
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
import mg.entreprise.gestionachats.service.ComptabiliteService;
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
    @Autowired ComptabiliteService comptabilite;
    String password;

    @Autowired mg.entreprise.gestionachats.service.integration.ValidationMontantPort validationMontant;

    @ParameterizedTest
    @CsvSource({"999999.99,COMPTABLE", "1000000.00,FINANCE"})
    void leMaximumDetermineLeCircuit(String maximum, String role) throws Exception {
        String code = "DA-SEUIL-" + UUID.randomUUID().toString().substring(0, 8);
        Long demande = jdbc.queryForObject("""
            insert into achats.demandes_achat(code, demandeur_id, departement_id, justification, date_souhaitee)
            select ?, demandeur_id, departement_id, 'Contrôle du seuil', current_date
            from achats.demandes_achat where code='DA-001' returning id
            """, Long.class, code);
        Long acteur = jdbc.queryForObject(
                "select id from achats.utilisateurs where nom_utilisateur='rasoa.marie'", Long.class);
        validationMontant.soumettre(demande, acteur, BigDecimal.ZERO, new BigDecimal(maximum), "");
        assertFalse(validationMontant.estFavorable(demande));
        assertEquals(role, jdbc.queryForObject("""
            select r.code from achats.validations_montant v
            join achats.roles r on r.id=v.role_validateur_id where v.demande_id=?
            """, String.class, demande));
        assertEquals(1, jdbc.queryForObject("""
            select count(*) from achats.historique_demandes where demande_id=?
            """, Integer.class, demande));
    }

    @Test
    void leJustificatifEstEnregistreAvecLePaiementEtReserveAuxRolesAutorises() throws Exception {
        Long facture = jdbc.queryForObject("select id from achats.factures where code='FAC-001'", Long.class);
        byte[] preuve = "%PDF-1.4\n%%EOF".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        var fichier = new org.springframework.mock.web.MockMultipartFile(
                "fichierJustificatif", "preuve.pdf", "application/pdf", preuve);
        String reference = "JUSTIF-" + UUID.randomUUID();
        mvc.perform(multipart("/comptable/paiements").file(fichier).with(csrf())
                .with(user("voahangy.lalao").roles("COMPTABLE"))
                .param("factureId", facture.toString()).param("datePaiement", java.time.LocalDate.now().toString())
                .param("modePaiement", "VIREMENT_BANCAIRE").param("referenceTransaction", reference)
                .param("montantPaye", "1.00"))
                .andExpect(redirectedUrl("/comptable/paiements"));
        Long paiement = jdbc.queryForObject("select id from achats.paiements where reference_transaction=?", Long.class, reference);
        mvc.perform(get("/comptable/paiements/{id}", paiement).with(user("voahangy.lalao").roles("COMPTABLE")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Télécharger le justificatif")));
        mvc.perform(get("/finance/paiements/{id}/justificatif", paiement).with(user("andry.hery").roles("FINANCE")))
                .andExpect(status().isOk()).andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(content().bytes(preuve));
        mvc.perform(get("/finance/paiements/{id}/justificatif", paiement).with(user("rakoto.jean").roles("DEMANDEUR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void lesOffresSontCompareesParLigneDuBesoin() throws Exception {
        for (String role : List.of("finance", "comptable")) {
            mvc.perform(get("/" + role + "/validation-offres").param("id", "DA-001")
                    .with(user(role.equals("finance") ? "andry.hery" : "voahangy.lalao")
                            .roles(role.toUpperCase(Locale.ROOT))))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Comparaison par produit et par fournisseur")))
                    .andExpect(content().string(containsString("Confirmer le choix")));
        }
    }

    @BeforeEach void preparerComptesDeTest() {
        password=UUID.randomUUID().toString();
        jdbc.update("update achats.utilisateurs set mot_de_passe_hash=?",encoder.encode(password));
        em.clear();
    }

    @ParameterizedTest
    @CsvSource({
        "rakoto.jean,DEMANDEUR,/demandes,Nouvelle demande",
        "rasoa.marie,SERVICE_ACHAT,/achats/demandes,Fournisseurs et offres",
        "andry.hery,FINANCE,/finance/validation-demandes,Validation des demandes",
        "voahangy.lalao,COMPTABLE,/comptable/validation-demandes,Facture",
        "tiana.faly,MAGASIN,/magasin/bons-reception,Bon de réception",
        "hery.direction,DIRECTION,/direction/demandes,Décision sur les offres"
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
                String cible=route.replace("/demandes/detail","/demandes/DA-001")
                    .replace("/achats/demandes/detail","/achats/demandes/DA-001")
                    .replace("/achats/bons-commande/detail","/achats/bons-commande/BC-001");
                if(cible.equals("/direction/detail-demande")) cible+="?demande=DA-001";
                if(cible.equals("/direction/detail-bc")) cible+="?commande=BC-001";
                if(cible.equals("/direction/detail-facture")) cible+="?id="+jdbc.queryForObject("select id from achats.factures where code='FAC-001'",Long.class);
                if(cible.equals("/direction/detail-paiement")) cible+="?id="+jdbc.queryForObject("select id from achats.paiements order by id limit 1",Long.class);
                if(cible.equals("/magasin/detail-bon-retour")) cible+="?code=RET-001";
                if(cible.equals("/direction/detail-validation-offre")) cible+="?choixId="+choixId;
                mvc.perform(get(cible).with(user(logins.get(role.getKey())).roles(role.getKey())))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(org.springframework.http.MediaType.TEXT_HTML));
                ecrans++;
            }
        assertEquals(EcranRoutes.PAR_ROLE.values().stream().mapToInt(Map::size).sum(),ecrans);
        jdbc.update("delete from achats.validations_montant where demande_id=(select id from achats.demandes_achat where code=?)", "DA-001");
        mvc.perform(get("/achats/demandes/DA-001/offres").with(user("rasoa.marie").roles("SERVICE_ACHAT"))).andExpect(status().isConflict());
    }

    @Test void receptionEtValidationRestentSansEcritureDev1() throws Exception {
        mvc.perform(post("/magasin/creer-bon-reception").with(user("tiana.faly").roles("MAGASIN")).with(csrf()))
            .andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/finance/validation-demandes").with(user("andry.hery").roles("FINANCE")).with(csrf()))
            .andExpect(status().isMethodNotAllowed());
    }

    @Test void financeTraiteLesAvoirsEtPaiementsEtLeCreateurNePeutPasApprouverSonPropreAvoir() throws Exception {
        Long comptableId=jdbc.queryForObject("select id from achats.utilisateurs where nom_utilisateur='voahangy.lalao'",Long.class);
        Long financeId=jdbc.queryForObject("select id from achats.utilisateurs where nom_utilisateur='andry.hery'",Long.class);
        Long factureId=jdbc.queryForObject("select id from achats.factures where code='FAC-001'",Long.class);
        Long ligneId=jdbc.queryForObject("""
            select fl.id from achats.facture_lignes fl
             where fl.facture_id=? and fl.quantite>coalesce((select sum(al.quantite) from achats.avoir_lignes al join achats.avoirs av on av.id=al.avoir_id where al.facture_ligne_id=fl.id and av.statut in ('EN_ATTENTE','VALIDE')),0)
             order by fl.id limit 1
            """,Long.class,factureId);
        Long avoirId=jdbc.queryForObject("""
            insert into achats.avoirs(code,facture_id,date_avoir,motif,statut,cree_par_id)
            values(?,? ,current_date,'Test validation','EN_ATTENTE',?) returning id
            """,Long.class,"AV-TEST-"+UUID.randomUUID().toString().substring(0,8),factureId,comptableId);
        jdbc.update("""
            insert into achats.avoir_lignes(avoir_id,facture_ligne_id,quantite,prix_unitaire_ht,taux_tva)
            select ?,id,0.001,prix_unitaire_ht,taux_tva from achats.facture_lignes where id=?
            """,avoirId,ligneId);

        mvc.perform(post("/finance/avoirs/{id}/decision",avoirId).with(user("voahangy.lalao").roles("COMPTABLE"))
                .with(csrf()).param("accepte","true"))
            .andExpect(status().isForbidden());
        assertEquals("EN_ATTENTE",jdbc.queryForObject("select statut from achats.avoirs where id=?",String.class,avoirId));

        mvc.perform(post("/finance/avoirs/{id}/decision",avoirId).with(user("andry.hery").roles("FINANCE"))
                .with(csrf()).param("accepte","true"))
            .andExpect(status().is3xxRedirection());
        assertEquals("VALIDE",jdbc.queryForObject("select statut from achats.avoirs where id=?",String.class,avoirId));
        assertEquals(financeId,jdbc.queryForObject("select valide_par_id from achats.avoirs where id=?",Long.class,avoirId));

        Long paiementId=jdbc.queryForObject("""
            insert into achats.paiements(code,facture_id,date_paiement,mode_paiement,reference_transaction,montant_paye,statut,cree_par_id)
            values(?,?,current_date,'VIREMENT_BANCAIRE','VIR-TEST-001',1,'EN_ATTENTE',?) returning id
            """,Long.class,"PAY-TEST-"+UUID.randomUUID().toString().substring(0,8),factureId,comptableId);
        mvc.perform(post("/finance/paiements/{id}/decision",paiementId).with(user("andry.hery").roles("FINANCE"))
                .with(csrf()).param("accepte","true"))
            .andExpect(status().is3xxRedirection());
        assertEquals("VALIDE",jdbc.queryForObject("select statut from achats.paiements where id=?",String.class,paiementId));
        assertEquals(financeId,jdbc.queryForObject("select valide_par_id from achats.paiements where id=?",Long.class,paiementId));

        Long paiementRefuseId=jdbc.queryForObject("""
            insert into achats.paiements(code,facture_id,date_paiement,mode_paiement,montant_paye,statut,cree_par_id)
            values(?,?,current_date,'CHEQUE',1,'EN_ATTENTE',?) returning id
            """,Long.class,"PAY-TEST-"+UUID.randomUUID().toString().substring(0,8),factureId,comptableId);
        mvc.perform(post("/finance/paiements/{id}/decision",paiementRefuseId).with(user("andry.hery").roles("FINANCE"))
                .with(csrf()).param("accepte","false").param("commentaire","Justificatif manquant"))
            .andExpect(status().is3xxRedirection());
        assertEquals("REFUSE",jdbc.queryForObject("select statut from achats.paiements where id=?",String.class,paiementRefuseId));
        assertEquals("Justificatif manquant",jdbc.queryForObject("select commentaire_validation from achats.paiements where id=?",String.class,paiementRefuseId));
    }

    @Test void avoirRefuseLaQuantiteQuiDepasseLeResteCreditable() {
        Long factureId=jdbc.queryForObject("select id from achats.factures where code='FAC-001'",Long.class);
        Long comptableId=jdbc.queryForObject("select id from achats.utilisateurs where nom_utilisateur='voahangy.lalao'",Long.class);
        Map<String,Object> ligne=jdbc.queryForMap("""
            select fl.id, fl.quantite-coalesce(sum(case when av.statut in ('EN_ATTENTE','VALIDE') then al.quantite else 0 end),0) as reste
              from achats.facture_lignes fl left join achats.avoir_lignes al on al.facture_ligne_id=fl.id
              left join achats.avoirs av on av.id=al.avoir_id
             where fl.facture_id=? group by fl.id having fl.quantite-coalesce(sum(case when av.statut in ('EN_ATTENTE','VALIDE') then al.quantite else 0 end),0)>0
             order by fl.id limit 1
            """,factureId);
        BigDecimal auDessus=((BigDecimal)ligne.get("reste")).add(new java.math.BigDecimal("0.001"));
        assertThrows(IllegalArgumentException.class,()->comptabilite.creerAvoir(factureId,java.time.LocalDate.now(),
            "Test limite quantité","",null,List.of(((Number)ligne.get("id")).longValue()),List.of(auDessus),comptableId));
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

    @Test void roleSelectionneDoitCorrespondreAuCompte() throws Exception {
        mvc.perform(post("/connexion").with(csrf()).param("nomUtilisateur","rakoto.jean")
                .param("password",password).param("role","FINANCE"))
            .andExpect(redirectedUrl("/connexion?erreur"));
        mvc.perform(post("/connexion").with(csrf()).param("nomUtilisateur","rakoto.jean")
                .param("password",password).param("role","DEMANDEUR"))
            .andExpect(redirectedUrl("/demandes"));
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
