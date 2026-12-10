package mg.entreprise.gestionachats.service.notification;

import java.util.List;
import java.util.Map;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import mg.entreprise.gestionachats.repository.referentiel.UtilisateurRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {
    private final JdbcTemplate jdbc; private final UtilisateurRepository utilisateurs;
    public NotificationServiceImpl(JdbcTemplate jdbc,UtilisateurRepository utilisateurs){this.jdbc=jdbc;this.utilisateurs=utilisateurs;}
    @Override @Transactional(readOnly=true)
    public List<Map<String,Object>> consulter(String login){
        var user=utilisateurs.findByNomUtilisateur(login).orElseThrow(()->new BusinessRuleException("Utilisateur introuvable."));
        return jdbc.queryForList("""
          SELECT n.id,n.message,n.cree_le,n.lu_le,n.demande_id,d.code AS demande,n.bon_reception_id,br.code AS bon_reception
          FROM achats.notifications n LEFT JOIN achats.demandes_achat d ON d.id=n.demande_id
          LEFT JOIN achats.bons_reception br ON br.id=n.bon_reception_id
          WHERE n.destinataire_user_id=? OR n.destinataire_role_id=? ORDER BY n.cree_le DESC,n.id DESC
          """,user.getId(),user.getRoleId());
    }
}
