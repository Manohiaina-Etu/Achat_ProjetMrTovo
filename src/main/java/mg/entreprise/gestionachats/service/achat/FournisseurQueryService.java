package mg.entreprise.gestionachats.service.achat;

import mg.entreprise.gestionachats.repository.ConsultationRepository;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class FournisseurQueryService {
    private final ConsultationRepository q;
    public FournisseurQueryService(ConsultationRepository q) { this.q=q; }
    public List<Map<String,Object>> tous() { return q.liste("select id,code,nom,telephone,email from achats.fournisseurs where actif order by nom"); }
}
