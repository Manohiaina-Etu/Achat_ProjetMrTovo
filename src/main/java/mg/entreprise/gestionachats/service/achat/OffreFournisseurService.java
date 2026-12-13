package mg.entreprise.gestionachats.service.achat;

import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.Validator;
import mg.entreprise.gestionachats.dto.achat.*;
import mg.entreprise.gestionachats.entity.achat.*;
import mg.entreprise.gestionachats.entity.demande.DemandeAchatLigne;
import mg.entreprise.gestionachats.repository.demande.DemandeAchatRepository;
import mg.entreprise.gestionachats.repository.referentiel.*;
import mg.entreprise.gestionachats.repository.achat.OffreFournisseurRepository;
import mg.entreprise.gestionachats.service.integration.ValidationMontantPort;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import mg.entreprise.gestionachats.common.exception.*;
import org.springframework.stereotype.Service;
import mg.entreprise.gestionachats.service.demande.DemandeWorkflowService;
import org.springframework.transaction.annotation.Transactional;
@Service
public class OffreFournisseurService {
    private final DemandeWorkflowService workflow;
    private final EntityManager em; private final DemandeAchatRepository demandes; private final FournisseurRepository fournisseurs; private final ParametresAchatsRepository params; private final OffreFournisseurRepository offres; private final ValidationMontantPort validation; private final UtilisateurService users; private final Validator validator;
    public OffreFournisseurService(EntityManager em,DemandeAchatRepository d,FournisseurRepository f,ParametresAchatsRepository p,OffreFournisseurRepository o,ValidationMontantPort v,UtilisateurService u,Validator validator, DemandeWorkflowService workflow) {this.workflow=workflow;this.em=em;demandes=d;fournisseurs=f;params=p;offres=o;validation=v;users=u;this.validator=validator;}
    public void verifierValidation(Long id) { if(!validation.estFavorable(id)) throw new BusinessRuleException("Validation favorable du montant obligatoire avant les offres"); }
    @Transactional
    public String enregistrer(String code,String login,OffreForm form) {
        var acteur=users.courant(login);
        if (!Boolean.TRUE.equals(acteur.getActif()) || !"SERVICE_ACHAT".equals(acteur.getRole().getCode())) throw new org.springframework.security.access.AccessDeniedException("Action réservée au Service Achat");
        if(!validator.validate(form).isEmpty()) throw new BusinessRuleException("Offre invalide : vérifiez les lignes, délais, prix et TVA");
        var d=demandes.findByCode(code).orElseThrow(()->new ResourceNotFoundException("Demande introuvable")); em.lock(d,LockModeType.PESSIMISTIC_WRITE); verifierValidation(d.getId());
        if(!Boolean.TRUE.equals(fournisseurs.findById(form.getFournisseurId()).orElseThrow(()->new BusinessRuleException("Fournisseur inconnu")).getActif())) throw new BusinessRuleException("Fournisseur inactif");
        Long nombre=em.createQuery("select count(o) from OffreFournisseur o where o.demandeId=:d",Long.class).setParameter("d",d.getId()).getSingleResult();
        var limite=params.findAll().stream().findFirst().orElseThrow(()->new BusinessRuleException("Paramètres achats absents")).getNombreMaxOffres();
        if(nombre>=limite) throw new BusinessRuleException("Limite d'offres atteinte : "+limite);
        if(em.createQuery("select count(o) from OffreFournisseur o where o.demandeId=:d and o.fournisseurId=:f",Long.class).setParameter("d",d.getId()).setParameter("f",form.getFournisseurId()).getSingleResult()>0) throw new BusinessRuleException("Une offre existe déjà pour ce fournisseur");
        var allowed=em.createQuery("select l from DemandeAchatLigne l where l.demandeId=:d",DemandeAchatLigne.class).setParameter("d",d.getId()).getResultList();
        Set<Long> seen=new HashSet<>();
        if(em.createQuery("select count(b) from BonCommande b where b.demandeId=:d",Long.class).setParameter("d",d.getId()).getSingleResult()>0) throw new BusinessRuleException("Un bon de commande existe déjà : ajout d’offre interdit");
        for(var l:form.getLignes()) if(!seen.add(l.getDemandeLigneId()) || allowed.stream().noneMatch(a->a.getId().equals(l.getDemandeLigneId()))) throw new BusinessRuleException("Ligne hors demande ou en doublon");
        var lignesCalcul=new ArrayList<MontantsOffre.Ligne>();
        for(var ligne:form.getLignes()) { var dl=allowed.stream().filter(a->a.getId().equals(ligne.getDemandeLigneId())).findFirst().orElseThrow(); lignesCalcul.add(new MontantsOffre.Ligne(dl.getQuantite(),ligne.getPrixUnitaireHt(),ligne.getTauxTva())); }
        MontantsOffre.calculer(lignesCalcul);
        var o=new OffreFournisseur(); o.setCode("OF-"+UUID.randomUUID().toString().replace("-","")); o.setDemandeId(d.getId()); o.setFournisseurId(form.getFournisseurId()); o.setDateOffre(form.getDateOffre()); o.setDelaiLivraisonJours(form.getDelaiLivraisonJours()); o.setDelaiPaiementJours(form.getDelaiPaiementJours()); o.setConditionVente(form.getConditionVente()); o.setCreeParId(users.courant(login).getId()); offres.saveAndFlush(o);
        for(var f:form.getLignes()) { var l=new OffreFournisseurLigne(); l.setOffreId(o.getId()); l.setDemandeId(d.getId()); l.setDemandeLigneId(f.getDemandeLigneId()); l.setPrixUnitaireHt(f.getPrixUnitaireHt()); l.setTauxTva(f.getTauxTva()); em.persist(l); }
        workflow.enregistrer(d.getId(), "OFFRE_" + o.getId(), "VALIDATION_OFFRE",
                "EN_ATTENTE", acteur.getId(), "Offre fournisseur enregistrée");
        em.flush(); return o.getCode();
    }
}
