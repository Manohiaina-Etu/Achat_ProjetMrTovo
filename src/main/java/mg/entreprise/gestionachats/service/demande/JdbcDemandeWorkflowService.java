package mg.entreprise.gestionachats.service.demande;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JdbcDemandeWorkflowService implements DemandeWorkflowService {
    private final JdbcTemplate jdbc;

    public JdbcDemandeWorkflowService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void enregistrer(Long demandeId, String evenement, String etatCode, String statutCode,
                            Long acteurId, String commentaire) {
        jdbc.update("""
            insert into achats.historique_demandes
                (demande_id, evenement_code, etat_id, statut_id, utilisateur_id, role_id, commentaire)
            select ?, ?, e.id, s.id, u.id, u.role_id, ?
              from achats.etats_achat e
              join achats.statuts_demande s on s.code=?
              join achats.utilisateurs u on u.id=?
             where e.code=?
            on conflict (demande_id, evenement_code) do nothing
            """, demandeId, evenement, commentaire == null ? "" : commentaire,
                statutCode, acteurId, etatCode);
    }
}
