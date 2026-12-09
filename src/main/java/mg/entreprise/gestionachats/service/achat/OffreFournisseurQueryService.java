package mg.entreprise.gestionachats.service.achat;

import mg.entreprise.gestionachats.repository.ConsultationRepository;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class OffreFournisseurQueryService {
    private final ConsultationRepository q;
    public OffreFournisseurQueryService(ConsultationRepository q) {this.q=q;}
    public List<Map<String,Object>> offres(String code) { return q.liste("select * from achats.v_offres_fournisseur_totaux where id_demande=? order by offre_id",code); }
    public List<Map<String,Object>> lignes(String code) { return q.liste("select * from achats.v_offres_fournisseur where id_demande=? order by offre_id,article_code",code); }
}
