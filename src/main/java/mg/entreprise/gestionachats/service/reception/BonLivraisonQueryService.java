package mg.entreprise.gestionachats.service.reception;

import org.springframework.stereotype.Service;
import mg.entreprise.gestionachats.repository.ConsultationRepository;
import java.util.*;
@Service
public class BonLivraisonQueryService implements BonLivraisonService {
    private final ConsultationRepository q;
    public BonLivraisonQueryService(ConsultationRepository q) { this.q=q; }
    @Override public List<Map<String,Object>> consulter() { return tous(); }
    public List<Map<String,Object>> tous() { return q.liste("select * from achats.v_bons_livraison order by id desc"); }
    public Map<String,Object> detail(String code) {return q.un("select * from achats.v_bons_livraison where id_bon_livraison=?",code);}
    public List<Map<String,Object>> lignes(Long id) {return q.liste("select l.quantite_annoncee,l.commentaire,a.nom article from achats.bons_livraison_lignes l join achats.bons_commande_lignes b on b.id=l.bon_commande_ligne_id join achats.demandes_achat_lignes d on d.id=b.demande_ligne_id join achats.articles a on a.id=d.article_id where l.bon_livraison_id=?",id);}
}
