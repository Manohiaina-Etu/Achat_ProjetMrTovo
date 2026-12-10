package mg.entreprise.gestionachats.service.demande;

import jakarta.persistence.EntityManager;
import mg.entreprise.gestionachats.entity.demande.HistoriqueDemande;
import mg.entreprise.gestionachats.repository.referentiel.*;
import mg.entreprise.gestionachats.repository.demande.DemandeAchatRepository;
import mg.entreprise.gestionachats.common.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class DemandeWorkflowService {
    private final EntityManager em; private final EtatAchatRepository etats; private final StatutDemandeRepository statuts; private final UtilisateurRepository users; private final DemandeAchatRepository demandes;
    public DemandeWorkflowService(EntityManager em,EtatAchatRepository e,StatutDemandeRepository s,UtilisateurRepository u,DemandeAchatRepository d) { this.em=em;etats=e;statuts=s;users=u;demandes=d; }
    @Transactional
    public void enregistrer(Long demandeId,String evenement,String etatCode,String statutCode,Long acteurId,String commentaire) {
        var d=demandes.findById(demandeId).orElseThrow(()->new ResourceNotFoundException("Demande introuvable"));
        em.lock(d,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        var u=users.findById(acteurId).orElseThrow();
        var h=new HistoriqueDemande(); h.setDemandeId(demandeId); h.setEvenementCode(evenement);
        h.setEtatId(etats.findByCode(etatCode).orElseThrow(()->new BusinessRuleException("État SQL absent : "+etatCode)).getId());
        h.setStatutId(statuts.findByCode(statutCode).orElseThrow(()->new BusinessRuleException("Statut SQL absent : "+statutCode)).getId());
        h.setUtilisateurId(u.getId()); h.setRoleId(u.getRoleId()); h.setCommentaire(commentaire==null?"":commentaire); em.persist(h);
    }
}
