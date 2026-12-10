package mg.entreprise.gestionachats.service.demande;

import java.util.*;
import mg.entreprise.gestionachats.repository.ConsultationRepository;
import mg.entreprise.gestionachats.service.auth.UtilisateurService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
@Service @Transactional(readOnly=true)
public class DemandeConsultationService {
    private final ConsultationRepository q; private final UtilisateurService users;
    public DemandeConsultationService(ConsultationRepository q,UtilisateurService u) {this.q=q;users=u;}
    public List<Map<String,Object>> accessibles(String login) {
        var u=users.courant(login);
        if(u.getRole().getCode().equals("DIRECTION")) return q.liste("select * from achats.v_demandes_achat order by date_demande desc,id desc");
        if(!u.getRole().getCode().equals("DEMANDEUR")) throw new AccessDeniedException("Consultation interdite");
        return q.liste("select * from achats.v_demandes_achat where departement_id=? order by date_demande desc,id desc",u.getDepartementId());
    }
    public Map<String,Object> detail(String code,String login) {
        var d=q.un("select * from achats.v_demandes_achat where id_demande=?",code); var u=users.courant(login); String role=u.getRole().getCode();
        if(!Set.of("DEMANDEUR","DIRECTION","SERVICE_ACHAT","FINANCE","COMPTABLE").contains(role)) throw new AccessDeniedException("Consultation interdite");
        if(role.equals("DEMANDEUR") && !Objects.equals(d.get("departement_id"),u.getDepartementId())) throw new AccessDeniedException("Demande hors département");
        return d;
    }
    public List<Map<String,Object>> lignes(String code) { return q.liste("select * from achats.v_lignes_demande_achat where id_demande=? order by numero_ligne",code); }
    public List<Map<String,Object>> historique(Long id) { return q.liste("select h.*,e.libelle etat,s.libelle statut,u.nom acteur,r.libelle role from achats.historique_demandes h join achats.etats_achat e on e.id=h.etat_id join achats.statuts_demande s on s.id=h.statut_id join achats.utilisateurs u on u.id=h.utilisateur_id join achats.roles r on r.id=h.role_id where h.demande_id=? order by h.date_evenement,h.id",id); }
}
