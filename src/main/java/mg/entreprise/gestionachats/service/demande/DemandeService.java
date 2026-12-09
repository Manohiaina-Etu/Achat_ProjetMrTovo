package mg.entreprise.gestionachats.service.demande;

import mg.entreprise.gestionachats.dto.demande.*;
import mg.entreprise.gestionachats.entity.demande.*;
import mg.entreprise.gestionachats.repository.demande.DemandeAchatRepository;
import mg.entreprise.gestionachats.repository.referentiel.*;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class DemandeService {
    private final UtilisateurService users; private final DemandeAchatRepository demandes; private final ArticleRepository articles; private final CentreDeCoutRepository centres; private final DemandeWorkflowService workflow; private final EntityManager em; private final Validator validator;
    public DemandeService(UtilisateurService u,DemandeAchatRepository d,ArticleRepository a,CentreDeCoutRepository c,DemandeWorkflowService w,EntityManager em,Validator v) {users=u;demandes=d;articles=a;centres=c;workflow=w;this.em=em;validator=v;}
    @Transactional
    public String creer(String login,DemandeForm form) {
        if(!validator.validate(form).isEmpty()) throw new BusinessRuleException("Demande invalide : vérifiez les champs et les lignes.");
        var u=users.courant(login);
        if(!Boolean.TRUE.equals(u.getActif()) || !java.util.Set.of("DEMANDEUR","DIRECTION").contains(u.getRole().getCode())) throw new org.springframework.security.access.AccessDeniedException("Création interdite");
        if(u.getDepartementId()==null || !Boolean.TRUE.equals(u.getDepartement().getActif())) throw new BusinessRuleException("Département actif obligatoire");
        var d=new DemandeAchat(); d.setCode("DA-"+UUID.randomUUID().toString().replace("-","")); d.setDemandeurId(u.getId()); d.setDepartementId(u.getDepartementId()); d.setJustification(form.getJustification().strip()); d.setDateSouhaitee(form.getDateSouhaitee()); demandes.saveAndFlush(d);
        short numero=0;
        for(var f:form.getLignes()) {
            var a=articles.findById(f.getArticleId()).orElseThrow(()->new BusinessRuleException("Article inconnu"));
            var c=centres.findById(f.getCentreCoutId()).orElseThrow(()->new BusinessRuleException("Centre de coût inconnu"));
            if(!Boolean.TRUE.equals(a.getActif()) || !Boolean.TRUE.equals(c.getActif()) || !c.getDepartementId().equals(u.getDepartementId())) throw new BusinessRuleException("Article inactif ou centre de coût hors département");
            var l=new DemandeAchatLigne(); l.setDemandeId(d.getId()); l.setNumeroLigne(++numero); l.setArticleId(a.getId()); l.setQuantite(f.getQuantite()); l.setDesignation(f.getDesignation()); l.setCentreCoutId(c.getId()); em.persist(l);
        }
        workflow.enregistrer(d.getId(),"CREATION","CREATION_DMD","EN_ATTENTE",u.getId(),"Demande créée"); em.flush(); return d.getCode();
    }
}
