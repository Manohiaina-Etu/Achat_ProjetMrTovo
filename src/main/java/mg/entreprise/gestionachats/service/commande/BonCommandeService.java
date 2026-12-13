package mg.entreprise.gestionachats.service.commande;

import java.util.*;
import jakarta.persistence.*;
import mg.entreprise.gestionachats.entity.commande.*;
import mg.entreprise.gestionachats.entity.demande.DemandeAchatLigne;
import mg.entreprise.gestionachats.entity.achat.OffreFournisseurLigne;
import mg.entreprise.gestionachats.repository.demande.DemandeAchatRepository;
import mg.entreprise.gestionachats.repository.commande.BonCommandeRepository;
import mg.entreprise.gestionachats.repository.achat.OffreFournisseurRepository;
import mg.entreprise.gestionachats.repository.ConsultationRepository;
import mg.entreprise.gestionachats.service.integration.OffreApprouveePort;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import mg.entreprise.gestionachats.service.demande.DemandeWorkflowService;
import mg.entreprise.gestionachats.common.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class BonCommandeService {
    private final EntityManager em; private final DemandeAchatRepository demandes; private final BonCommandeRepository commandes; private final OffreFournisseurRepository offres; private final OffreApprouveePort approval; private final UtilisateurService users; private final DemandeWorkflowService workflow; private final ConsultationRepository q;
    public BonCommandeService(EntityManager em,DemandeAchatRepository d,BonCommandeRepository b,OffreFournisseurRepository o,OffreApprouveePort a,UtilisateurService u,DemandeWorkflowService w,ConsultationRepository q) {this.em=em;demandes=d;commandes=b;offres=o;approval=a;users=u;workflow=w;this.q=q;}
    @Transactional(readOnly=true)
    public Map<String,Object> preparer(String code) {
        var d=demandes.findByCode(code).orElseThrow(()->new ResourceNotFoundException("Demande introuvable"));
        if (em.createQuery("select count(b) from BonCommande b where b.demandeId=:d", Long.class)
                .setParameter("d", d.getId()).getSingleResult() > 0)
            throw new BusinessRuleException("Un bon de commande existe déjà pour cette demande.");
        var a=approval.consulter(d.getId()).orElseThrow(()->new BusinessRuleException("Choix d'offre accepté par la Direction obligatoire"));
        var o=offres.findById(a.offreId()).orElseThrow(()->new BusinessRuleException("Offre approuvée introuvable"));
        if(!o.getDemandeId().equals(d.getId())) throw new BusinessRuleException("Offre approuvée hors demande");
        var result=new HashMap<String,Object>(); result.put("approbation",a); result.put("offre",q.un("select * from achats.v_offres_fournisseur_totaux where offre_id=?",a.offreId())); result.put("lignes",q.liste("select * from achats.v_offres_fournisseur where offre_id=?",a.offreId())); return result;
    }
    @Transactional
    public String creer(String code,String login) {
        var acteur=users.courant(login);
        if (!Boolean.TRUE.equals(acteur.getActif()) || !"SERVICE_ACHAT".equals(acteur.getRole().getCode())) throw new org.springframework.security.access.AccessDeniedException("Action réservée au Service Achat");
        var d=demandes.findByCode(code).orElseThrow(()->new ResourceNotFoundException("Demande introuvable")); em.lock(d,LockModeType.PESSIMISTIC_WRITE);
        if(em.createQuery("select count(b) from BonCommande b where b.demandeId=:d",Long.class).setParameter("d",d.getId()).getSingleResult()>0) throw new BusinessRuleException("Un bon de commande existe déjà pour cette demande");
        var approved=(OffreApprouveePort.Approbation)preparer(code).get("approbation");
        var o=offres.findById(approved.offreId()).orElseThrow(); em.lock(o,LockModeType.PESSIMISTIC_READ);
        var lignes=em.createQuery("select l from OffreFournisseurLigne l where l.offreId=:o",OffreFournisseurLigne.class).setParameter("o",o.getId()).getResultList();
        long total=em.createQuery("select count(l) from DemandeAchatLigne l where l.demandeId=:d",Long.class).setParameter("d",d.getId()).getSingleResult();
        if(lignes.isEmpty() || lignes.size()!=total) throw new BusinessRuleException("L'offre approuvée doit couvrir toutes les lignes de la demande");
        var b=new BonCommande(); b.setCode("BC-"+UUID.randomUUID().toString().replace("-","")); b.setDemandeId(d.getId()); b.setChoixOffreId(approved.choixId()); b.setFournisseurId(o.getFournisseurId()); b.setDelaiLivraisonJours(o.getDelaiLivraisonJours()); b.setDelaiPaiementJours(o.getDelaiPaiementJours()); b.setConditionVente(o.getConditionVente()); b.setCreeParId(users.courant(login).getId()); commandes.saveAndFlush(b);
        for(var f:lignes) {var dl=em.find(DemandeAchatLigne.class,f.getDemandeLigneId()); var l=new BonCommandeLigne(); l.setBonCommandeId(b.getId()); l.setDemandeLigneId(dl.getId()); l.setOffreLigneId(f.getId()); l.setQuantite(dl.getQuantite()); l.setPrixUnitaireHt(f.getPrixUnitaireHt()); l.setTauxTva(f.getTauxTva()); em.persist(l);}
        workflow.enregistrer(d.getId(),"BC_CREE","BON_DE_COMMANDE","VALIDE",b.getCreeParId(),"Bon de commande créé"); em.flush(); return b.getCode();
    }
    public List<Map<String,Object>> tous() { return q.liste("select * from achats.v_bons_commande order by date_creation desc,id desc"); }
    public Map<String,Object> detail(String code) { return q.un("select v.*,bc.delai_livraison_jours,bc.delai_paiement_jours from achats.v_bons_commande v join achats.bons_commande bc on bc.id=v.id where v.id_bon_commande=?",code); }
    public List<Map<String,Object>> lignes(String code) { return q.liste("select * from achats.v_bons_commande_lignes where id_bon_commande=?",code); }
}
