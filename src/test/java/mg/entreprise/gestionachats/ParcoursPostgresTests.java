package mg.entreprise.gestionachats;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import mg.entreprise.gestionachats.dto.demande.*;
import mg.entreprise.gestionachats.dto.achat.*;
import mg.entreprise.gestionachats.service.demande.*;
import mg.entreprise.gestionachats.service.achat.*;
import mg.entreprise.gestionachats.service.commande.*;
import mg.entreprise.gestionachats.service.reception.*;
import mg.entreprise.gestionachats.service.integration.*;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/** PostgreSQL réel. Seuls les contrats métier externes Dev 2/3 sont mockés. */
@SpringBootTest @AutoConfigureMockMvc @org.springframework.test.context.ActiveProfiles("test")
class ParcoursPostgresTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder encoder;
    @Autowired DemandeService demandes;
    @Autowired DemandeConsultationService consultation;
    @Autowired OffreFournisseurService offres;
    @Autowired OffreFournisseurQueryService queryOffres;
    @Autowired BonCommandeService commandes;
    @Autowired BonLivraisonQueryService livraisons;
    @Autowired AchatService achat;
    @Autowired DemandeWorkflowService workflow;
    @Autowired EntityManager em;
    @MockitoBean ValidationMontantPort validation;
    @MockitoBean MagasinWorkflowService stock;
    @MockitoBean ConsultationBudgetPort budget;
    @MockitoBean mg.entreprise.gestionachats.service.direction.DecisionDirectionServiceImpl approbation;
    String password;
    @BeforeEach void passwords() {
        password=UUID.randomUUID().toString();
        // Rolled back by transactional tests; use a dedicated database for this suite.
        jdbc.update("update achats.utilisateurs set mot_de_passe_hash=?",encoder.encode(password));
    }
    long id(String table,String code) { return jdbc.queryForObject("select id from achats."+table+" where code=?",Long.class,code); }
    long count(String table) { return jdbc.queryForObject("select count(*) from achats."+table,Long.class); }
    DemandeForm demande() {
        var f=new DemandeForm(); f.setJustification("Besoin de matériel pour le service");f.setDateSouhaitee(LocalDate.now().plusDays(5));
        for(String article:List.of("ART-ORD","ART-IMP")) {
            var l=new DemandeLigneForm();l.setArticleId(id("articles",article));l.setCentreCoutId(id("centres_de_cout","CC-INFO-001"));l.setDesignation("Équipement");l.setQuantite(new BigDecimal("2.500"));f.getLignes().add(l);
        }
        return f;
    }
    OffreForm offre(String code,String fournisseur) {
        var f=new OffreForm();f.setFournisseurId(id("fournisseurs",fournisseur));f.setDateOffre(LocalDate.now());f.setDelaiLivraisonJours((short)5);f.setDelaiPaiementJours((short)30);f.setConditionVente("Livraison incluse");
        for(var row:jdbc.queryForList("select l.id from achats.demandes_achat_lignes l join achats.demandes_achat d on d.id=l.demande_id where d.code=? order by l.numero_ligne",code)) {
            var l=new OffreLigneForm();l.setDemandeLigneId((Long)row.get("id"));l.setPrixUnitaireHt(new BigDecimal("125.30"));l.setTauxTva(new BigDecimal("20.00"));f.getLignes().add(l);
        } return f;
    }
    MockHttpSession connecter(String login,String destination) throws Exception {
        var result=mvc.perform(post("/connexion").with(csrf()).param("nomUtilisateur",login).param("password",password))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl(destination)).andReturn();
        return (MockHttpSession)result.getRequest().getSession(false);
    }
    @ParameterizedTest @Transactional
    @CsvSource({"rakoto.jean,/demandes,Nouvelle demande", "rasoa.marie,/achats/demandes,Fournisseurs et offres", "andry.hery,/finance/validation-demandes,Validation des demandes", "voahangy.lalao,/comptable/validation-demandes,Validation des demandes", "tiana.faly,/magasin/bons-reception,Bon de réception", "hery.direction,/direction/demandes,Demandes"})
    void sixRolesConnexionSidebarSessionDeconnexion(String login,String destination,String menu) throws Exception {
        var session=connecter(login,destination);
        mvc.perform(get(destination).session(session)).andExpect(status().isOk()).andExpect(content().string(containsString(menu)));
        mvc.perform(get("/").session(session)).andExpect(redirectedUrl(destination));
        if(!login.equals("rasoa.marie")) mvc.perform(get("/achats/fournisseurs").session(session)).andExpect(status().isForbidden());
        if(!login.equals("rakoto.jean")&&!login.equals("hery.direction")) mvc.perform(get("/demandes").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/deconnexion").with(csrf()).session(session)).andExpect(redirectedUrl("/connexion?deconnecte"));
        assertTrue(session.isInvalid());
        mvc.perform(get(destination)).andExpect(status().is3xxRedirection());
    }
    @Test @Transactional void mauvaisMotDePasseCsrfEtCompteDesactive() throws Exception {
        mvc.perform(post("/connexion").with(csrf()).param("nomUtilisateur","rakoto.jean").param("password","incorrect")).andExpect(redirectedUrl("/connexion?erreur"));
        mvc.perform(post("/connexion").param("nomUtilisateur","rakoto.jean").param("password",password)).andExpect(status().isForbidden());
        jdbc.update("update achats.utilisateurs set actif=false where nom_utilisateur='rakoto.jean'"); em.clear();
        mvc.perform(post("/connexion").with(csrf()).param("nomUtilisateur","rakoto.jean").param("password",password)).andExpect(redirectedUrl("/connexion?erreur"));
        mvc.perform(get("/connexion")).andExpect(status().isOk());
    }
    @Test @Transactional @WithMockUser(username="rakoto.jean",roles="DEMANDEUR")
    void demandeMultiligneHistoriquePerimetreEtFormulaire() throws Exception {
        mvc.perform(get("/demandes/nouvelle")).andExpect(status().isOk()).andExpect(content().string(containsString("CC-INFO-001"))).andExpect(content().string(not(containsString("CC-RH-001"))));
        String code=demandes.creer("rakoto.jean",demande());
        assertEquals(2,consultation.lignes(code).size()); assertEquals(1,consultation.historique(id("demandes_achat",code)).size());
        assertEquals("CREATION_DMD",consultation.detail(code,"rakoto.jean").get("etat_code"));
        mvc.perform(get("/demandes/"+code)).andExpect(status().isOk()).andExpect(content().string(containsString("Équipement")));
        jdbc.update("update achats.demandes_achat set departement_id=? where code=?",id("departements","DEP-RH"),code);
        mvc.perform(get("/demandes/"+code)).andExpect(status().isForbidden());
        assertTrue(consultation.accessibles("rakoto.jean").stream().noneMatch(d->d.get("id_demande").equals(code)));
        mvc.perform(post("/demandes").with(csrf()).param("justification","")).andExpect(status().isOk()).andExpect(content().string(containsString("error")));
    }
    @Test void rollbackDemandeSiDeuxiemeLigneInvalide() {
        long avant=count("demandes_achat"), lignes=count("demandes_achat_lignes"), histoires=count("historique_demandes");
        var f=demande();f.getLignes().get(1).setCentreCoutId(id("centres_de_cout","CC-RH-001"));
        assertThrows(BusinessRuleException.class,()->demandes.creer("rakoto.jean",f));
        assertEquals(avant,count("demandes_achat"));assertEquals(lignes,count("demandes_achat_lignes"));assertEquals(histoires,count("historique_demandes"));
        f.getLignes().get(0).setQuantite(BigDecimal.ZERO);assertThrows(BusinessRuleException.class,()->demandes.creer("rakoto.jean",f));
    }
    @Test @Transactional @WithMockUser(username="rasoa.marie",roles="SERVICE_ACHAT")
    void offresValidationDoublonLimiteCalculEtPages() throws Exception {
        String code=demandes.creer("rakoto.jean",demande());long d=id("demandes_achat",code);
        when(validation.estFavorable(d)).thenReturn(false);
        assertThrows(BusinessRuleException.class,()->offres.enregistrer(code,"rasoa.marie",offre(code,"FOUR-A")));
        when(validation.estFavorable(d)).thenReturn(true);
        offres.enregistrer(code,"rasoa.marie",offre(code,"FOUR-A"));
        var totals=queryOffres.offres(code).get(0);
        assertEquals(new BigDecimal("626.50"),totals.get("total_ht")); assertEquals(new BigDecimal("125.30"),totals.get("total_tva"));assertEquals(new BigDecimal("751.80"),totals.get("total_ttc"));
        assertThrows(BusinessRuleException.class,()->offres.enregistrer(code,"rasoa.marie",offre(code,"FOUR-A")));
        jdbc.update("update achats.parametres_achats set nombre_max_offres=1"); em.clear();
        assertThrows(BusinessRuleException.class,()->offres.enregistrer(code,"rasoa.marie",offre(code,"FOUR-B")));
        mvc.perform(get("/achats/demandes/"+code+"/offres")).andExpect(status().isOk()).andExpect(content().string(containsString("751.80")));
        when(stock.disponible(anyLong())).thenReturn(BigDecimal.ZERO);when(budget.consulter(anyLong())).thenReturn(List.of());
        mvc.perform(get("/achats/demandes/"+code)).andExpect(status().isOk());
        mvc.perform(get("/achats/fournisseurs")).andExpect(status().isOk());
    }
    @Test @Transactional void lignesOffreHorsDemandeEtDoublonRejetees() {
        String code=demandes.creer("rakoto.jean",demande()); when(validation.estFavorable(anyLong())).thenReturn(true);
        var f=offre(code,"FOUR-A"); f.getLignes().add(f.getLignes().get(0));
        long avant=count("offres_fournisseur");assertThrows(BusinessRuleException.class,()->offres.enregistrer(code,"rasoa.marie",f));assertEquals(avant,count("offres_fournisseur"));
        var invalid=offre(code,"FOUR-A");invalid.getLignes().get(0).setDemandeLigneId(-1L);
        assertThrows(BusinessRuleException.class,()->offres.enregistrer(code,"rasoa.marie",invalid));
    }
    @Test @Transactional void transmissionStockPrixEtContratMontant() {
        // Article historique facturé existant : pas de prix inventé en absence d'historique.
        var f=demande();for(var l:f.getLignes()) l.setArticleId(id("articles","ART-ORD"));
        String code=demandes.creer("rakoto.jean",f);long d=id("demandes_achat",code);
        when(stock.disponible(anyLong())).thenReturn(BigDecimal.ZERO);when(budget.consulter(anyLong())).thenReturn(List.of());
        achat.transmettre(code,"rasoa.marie","À valider");
        verify(validation).soumettre(eq(d),eq(id("utilisateurs","USR-ACH-001")),eq(new BigDecimal("9500000.00")),eq(new BigDecimal("9500000.00")),eq("À valider"));
        assertEquals("INDISPONIBLE",consultation.lignes(code).get(0).get("statut_stock"));
        assertEquals(2,achat.diagnostic(d).size());
    }
    @Test @Transactional @WithMockUser(username="rasoa.marie",roles="SERVICE_ACHAT")
    void bcApprobationCopiePrixDoublonEtLivraisons() throws Exception {
        String code=demandes.creer("rakoto.jean",demande());long d=id("demandes_achat",code);
        when(approbation.consulter(d)).thenReturn(Optional.empty());assertThrows(BusinessRuleException.class,()->commandes.creer(code,"rasoa.marie"));
        when(validation.estFavorable(d)).thenReturn(true);String oc=offres.enregistrer(code,"rasoa.marie",offre(code,"FOUR-A"));long o=id("offres_fournisseur",oc);
        // Fixture appartenant aux autres développeurs : exclusivement dans les tests.
        long choix=jdbc.queryForObject("insert into achats.choix_offres(demande_id,offre_id,choisi_par_id,montant_ttc) values(?,?,?,?) returning id",Long.class,d,o,id("utilisateurs","USR-FIN-001"),new BigDecimal("751.80"));
        jdbc.update("insert into achats.decisions_direction(choix_offre_id,decision,decide_par_id,date_decision) values(?,'ACCEPTER',?,current_timestamp)",choix,id("utilisateurs","USR-DIR-001"));
        when(approbation.consulter(d)).thenReturn(Optional.of(new OffreApprouveePort.Approbation(choix,o)));
        mvc.perform(get("/achats/bons-commande/nouveau").param("demande",code)).andExpect(status().isOk());
        String bc=commandes.creer(code,"rasoa.marie"); assertEquals(2,commandes.lignes(bc).size());assertEquals(new BigDecimal("751.80"),commandes.detail(bc).get("total_ttc"));
        assertThrows(BusinessRuleException.class,()->commandes.creer(code,"rasoa.marie"));
        jdbc.update("update achats.offres_fournisseur_lignes set prix_unitaire_ht=999 where offre_id=?",o);
        assertEquals(new BigDecimal("751.80"),commandes.detail(bc).get("total_ttc"));
        mvc.perform(get("/achats/bons-commande")).andExpect(status().isOk());mvc.perform(get("/achats/bons-commande/"+bc)).andExpect(status().isOk());
        assertFalse(livraisons.tous().isEmpty());var bl=livraisons.tous().get(0);assertFalse(livraisons.lignes((Long)bl.get("id")).isEmpty());
        mvc.perform(get("/achats/bons-livraison")).andExpect(status().isOk());mvc.perform(get("/achats/bons-livraison/"+bl.get("id_bon_livraison"))).andExpect(status().isOk());
        mvc.perform(post("/achats/bons-livraison").with(csrf())).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/achats/bons-commande/ABSENT")).andExpect(status().isNotFound());
    }

    @Test @Transactional @WithMockUser(username="rakoto.jean",roles="DEMANDEUR")
    void creationMvcIgnoreLesIdentitesInjectees() throws Exception {
        var resultat=mvc.perform(post("/demandes").with(csrf())
                .param("justification","Création MVC vérifiée").param("dateSouhaitee",LocalDate.now().plusDays(10).toString())
                .param("demandeurId",String.valueOf(id("utilisateurs","USR-DIR-001")))
                .param("departementId",String.valueOf(id("departements","DEP-RH")))
                .param("lignes[0].articleId",String.valueOf(id("articles","ART-ORD")))
                .param("lignes[0].centreCoutId",String.valueOf(id("centres_de_cout","CC-INFO-001")))
                .param("lignes[0].designation","Poste de travail").param("lignes[0].quantite","2.5")
                .param("lignes[1].articleId",String.valueOf(id("articles","ART-IMP")))
                .param("lignes[1].centreCoutId",String.valueOf(id("centres_de_cout","CC-INFO-001")))
                .param("lignes[1].designation","Imprimante").param("lignes[1].quantite","1"))
            .andExpect(status().is3xxRedirection()).andReturn();
        String code=resultat.getResponse().getRedirectedUrl().substring("/demandes/".length());
        var d=consultation.detail(code,"rakoto.jean");
        assertEquals(id("utilisateurs","USR-012"),d.get("demandeur_id"));
        assertEquals(id("departements","DEP-INFO"),d.get("departement_id"));
        assertEquals(2,consultation.lignes(code).size());
        assertNotNull(consultation.detail(code,"hery.direction"));
    }

    @Test @Transactional void articlesCentresEtActeursInactifsSontRejetes() {
        jdbc.update("update achats.articles set actif=false where code='ART-ORD'");em.clear();
        assertThrows(BusinessRuleException.class,()->demandes.creer("rakoto.jean",demande()));
        jdbc.update("update achats.articles set actif=true where code='ART-ORD'");
        jdbc.update("update achats.centres_de_cout set actif=false where code='CC-INFO-001'");em.clear();
        assertThrows(BusinessRuleException.class,()->demandes.creer("rakoto.jean",demande()));
        jdbc.update("update achats.centres_de_cout set actif=true where code='CC-INFO-001'");em.clear();
        assertThrows(org.springframework.security.access.AccessDeniedException.class,()->demandes.creer("rasoa.marie",demande()));
        jdbc.update("update achats.utilisateurs set actif=false where code='USR-012'");em.clear();
        assertThrows(org.springframework.security.access.AccessDeniedException.class,()->demandes.creer("rakoto.jean",demande()));
        var f=demande();f.getLignes().add(null);
        assertThrows(BusinessRuleException.class,()->demandes.creer("rakoto.jean",f));
    }

    @Test @Transactional void traitementRespecteLEtatEtLesStocksSansDoubleComptage() {
        var f=demande();for(var ligne:f.getLignes()) ligne.setArticleId(id("articles","ART-ORD"));
        String code=demandes.creer("rakoto.jean",f);long d=id("demandes_achat",code);
        when(stock.disponible(anyLong())).thenReturn(new BigDecimal("3.000"));
        when(budget.consulter(anyLong())).thenAnswer(i->jdbc.queryForList("select * from achats.v_budget_centres_cout where id=?",i.getArgument(0,Long.class)));
        var diagnostic=achat.diagnostic(d);var total=achat.estimation(diagnostic);
        assertEquals("DISPONIBLE",diagnostic.get(0).get("statut_stock_calcule"));
        assertEquals("INDISPONIBLE",diagnostic.get(1).get("statut_stock_calcule"));
        assertEquals(new BigDecimal("4750000.00"),total.get("maximum"));
        assertTrue(Boolean.TRUE.equals(total.get("complete")));
        assertFalse(((List<?>)diagnostic.get(0).get("budgets")).isEmpty());
        assertTrue(achat.aTraiter().stream().anyMatch(r->r.get("id").equals(d)));
        workflow.enregistrer(d,"TEST_TRANSMISSION","VALIDATION_MONTANT","EN_ATTENTE",id("utilisateurs","USR-ACH-001"),"Transmission de test");em.flush();
        assertFalse(achat.aTraiter().stream().anyMatch(r->r.get("id").equals(d)));
        assertThrows(BusinessRuleException.class,()->achat.transmettre(code,"rasoa.marie",""));
    }

    @Test void echecDuContratMontantAnnuleLesEstimations() {
        String code=demandes.creer("rakoto.jean",demande());long d=id("demandes_achat",code);
        try {
            when(stock.disponible(anyLong())).thenReturn(BigDecimal.ZERO);
            doThrow(new BusinessRuleException("Service Dev 2 indisponible")).when(validation).soumettre(anyLong(),anyLong(),any(),any(),anyString());
            assertThrows(BusinessRuleException.class,()->achat.transmettre(code,"rasoa.marie","Test rollback"));
            assertTrue(consultation.lignes(code).stream().allMatch(l->l.get("pu_min_estime")==null && l.get("pu_max_estime")==null));
            assertEquals(1,consultation.historique(d).size());
            assertEquals("CREATION_DMD",consultation.detail(code,"rakoto.jean").get("etat_code"));
        } finally { jdbc.update("delete from achats.demandes_achat where id=?",d); }
    }

    @Test @Transactional void absenceDePrixBloqueSansEstimationInventee() {
        var f=demande();f.getLignes().forEach(l->l.setArticleId(id("articles","ART-FAR")));
        String code=demandes.creer("rakoto.jean",f);long d=id("demandes_achat",code);
        when(stock.disponible(anyLong())).thenReturn(BigDecimal.ZERO);
        assertFalse(Boolean.TRUE.equals(achat.estimation(achat.diagnostic(d)).get("complete")));
        assertThrows(BusinessRuleException.class,()->achat.transmettre(code,"rasoa.marie",""));
        verifyNoInteractions(validation);
    }

    @Test @Transactional void prixTvaFournisseurEtRoleOffreSontControles() {
        String code=demandes.creer("rakoto.jean",demande());when(validation.estFavorable(anyLong())).thenReturn(true);
        var f=offre(code,"FOUR-A");f.getLignes().get(0).setTauxTva(new BigDecimal("100.01"));
        assertThrows(BusinessRuleException.class,()->offres.enregistrer(code,"rasoa.marie",f));
        f.getLignes().get(0).setTauxTva(BigDecimal.ZERO);f.getLignes().get(0).setPrixUnitaireHt(new BigDecimal("-1"));
        assertThrows(BusinessRuleException.class,()->offres.enregistrer(code,"rasoa.marie",f));
        f.getLignes().get(0).setPrixUnitaireHt(BigDecimal.ONE);
        jdbc.update("update achats.fournisseurs set actif=false where code='FOUR-A'");em.clear();
        assertThrows(BusinessRuleException.class,()->offres.enregistrer(code,"rasoa.marie",f));
        assertThrows(org.springframework.security.access.AccessDeniedException.class,()->offres.enregistrer(code,"rakoto.jean",f));
        assertThrows(org.springframework.security.access.AccessDeniedException.class,()->commandes.creer(code,"rakoto.jean"));
        assertThrows(org.springframework.security.access.AccessDeniedException.class,()->achat.transmettre(code,"rakoto.jean",""));
    }

    @Test @Transactional void bcRefuseOffreDuneAutreDemandeEtOffreIncomplete() {
        String code=demandes.creer("rakoto.jean",demande());String autre=demandes.creer("rakoto.jean",demande());
        long d=id("demandes_achat",code);when(validation.estFavorable(anyLong())).thenReturn(true);
        String offreAutre=offres.enregistrer(autre,"rasoa.marie",offre(autre,"FOUR-A"));
        when(approbation.consulter(d)).thenReturn(Optional.of(new OffreApprouveePort.Approbation(-1L,id("offres_fournisseur",offreAutre))));
        assertThrows(BusinessRuleException.class,()->commandes.preparer(code));
        var partielle=offre(code,"FOUR-A");partielle.getLignes().remove(1);
        String oc=offres.enregistrer(code,"rasoa.marie",partielle);
        when(approbation.consulter(d)).thenReturn(Optional.of(new OffreApprouveePort.Approbation(-1L,id("offres_fournisseur",oc))));
        long avant=count("bons_commande");
        assertThrows(BusinessRuleException.class,()->commandes.creer(code,"rasoa.marie"));
        assertEquals(avant,count("bons_commande"));
    }

    private List<Object> deuxAppels(java.util.concurrent.Callable<String> premier,java.util.concurrent.Callable<String> second) throws Exception {
        var pool=java.util.concurrent.Executors.newFixedThreadPool(2);
        var depart=new java.util.concurrent.CyclicBarrier(2);
        try {
            List<java.util.concurrent.Future<Object>> futures=new ArrayList<>();
            for(var action:List.of(premier,second)) futures.add(pool.submit(()-> {
                depart.await(5,java.util.concurrent.TimeUnit.SECONDS);
                try {return action.call();} catch(BusinessRuleException refus) {return refus;}
            }));
            return List.of(futures.get(0).get(20,java.util.concurrent.TimeUnit.SECONDS),futures.get(1).get(20,java.util.concurrent.TimeUnit.SECONDS));
        } finally {pool.shutdownNow();}
    }

    @Test void concurrenceRespecteLaLimiteOffresPostgres() throws Exception {
        String code=demandes.creer("rakoto.jean",demande());long d=id("demandes_achat",code);
        int limite=jdbc.queryForObject("select nombre_max_offres from achats.parametres_achats",Integer.class);
        try {
            jdbc.update("update achats.parametres_achats set nombre_max_offres=1");when(validation.estFavorable(d)).thenReturn(true);
            var resultats=deuxAppels(()->offres.enregistrer(code,"rasoa.marie",offre(code,"FOUR-A")),()->offres.enregistrer(code,"rasoa.marie",offre(code,"FOUR-B")));
            assertEquals(1,resultats.stream().filter(String.class::isInstance).count());
            assertEquals(1,resultats.stream().filter(BusinessRuleException.class::isInstance).count());
            assertEquals(1,jdbc.queryForObject("select count(*) from achats.offres_fournisseur where demande_id=?",Integer.class,d));
            assertEquals(2,jdbc.queryForObject("select count(*) from achats.offres_fournisseur_lignes where demande_id=?",Integer.class,d));
        } finally {
            jdbc.update("delete from achats.demandes_achat where id=?",d);
            jdbc.update("update achats.parametres_achats set nombre_max_offres=?",limite);
        }
    }

    @Test void concurrenceNeCreeQuUnSeulBonCommande() throws Exception {
        String code=demandes.creer("rakoto.jean",demande());long d=id("demandes_achat",code);
        try {
            when(validation.estFavorable(d)).thenReturn(true);
            long o=id("offres_fournisseur",offres.enregistrer(code,"rasoa.marie",offre(code,"FOUR-A")));
            long choix=jdbc.queryForObject("insert into achats.choix_offres(demande_id,offre_id,choisi_par_id,montant_ttc) values(?,?,?,?) returning id",Long.class,d,o,id("utilisateurs","USR-FIN-001"),new BigDecimal("751.80"));
            jdbc.update("insert into achats.decisions_direction(choix_offre_id,decision,decide_par_id,date_decision) values(?,'ACCEPTER',?,current_timestamp)",choix,id("utilisateurs","USR-DIR-001"));
            when(approbation.consulter(d)).thenReturn(Optional.of(new OffreApprouveePort.Approbation(choix,o)));
            var resultats=deuxAppels(()->commandes.creer(code,"rasoa.marie"),()->commandes.creer(code,"rasoa.marie"));
            assertEquals(1,resultats.stream().filter(String.class::isInstance).count());
            assertEquals(1,resultats.stream().filter(BusinessRuleException.class::isInstance).count());
            assertEquals(1,jdbc.queryForObject("select count(*) from achats.bons_commande where demande_id=?",Integer.class,d));
            assertEquals(2,commandes.lignes((String)resultats.stream().filter(String.class::isInstance).findFirst().orElseThrow()).size());
        } finally {
            jdbc.update("delete from achats.bons_commande_lignes where bon_commande_id in (select id from achats.bons_commande where demande_id=?)",d);
            jdbc.update("delete from achats.bons_commande where demande_id=?",d);
            jdbc.update("delete from achats.demandes_achat where id=?",d);
        }
    }
}
