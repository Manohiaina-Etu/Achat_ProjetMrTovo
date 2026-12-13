package mg.entreprise.gestionachats.service.integration;

import java.math.BigDecimal;
import mg.entreprise.gestionachats.common.exception.BusinessRuleException;
import mg.entreprise.gestionachats.service.demande.DemandeWorkflowService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ValidationMontantService implements ValidationMontantPort {
    private final JdbcTemplate jdbc;
    private final DemandeWorkflowService workflow;

    public ValidationMontantService(JdbcTemplate jdbc, DemandeWorkflowService workflow) {
        this.jdbc = jdbc;
        this.workflow = workflow;
    }

    @Override
    @Transactional
    public void soumettre(Long demandeId, Long acteurId, BigDecimal minimum, BigDecimal maximum, String commentaire) {
        var circuits = jdbc.queryForList("""
            select c.id, c.role_id from achats.circuits_validation_montant c
            join achats.roles r on r.id=c.role_id
            where c.actif and r.code in ('FINANCE','COMPTABLE')
              and ? >= c.montant_min and (c.montant_max is null or ? <= c.montant_max)
            """, maximum, maximum);
        if (circuits.size() != 1) {
            throw new BusinessRuleException("Le montant doit correspondre à un seul circuit de validation actif.");
        }
        var circuit = circuits.get(0);
        Long validationId = jdbc.queryForObject("""
            insert into achats.validations_montant
                (demande_id, numero_tentative, circuit_id, role_validateur_id, statut_id, montant_min, montant_max)
            select ?, coalesce(max(numero_tentative),0)+1, ?, ?,
                   (select id from achats.statuts_demande where code='EN_ATTENTE'), ?, ?
              from achats.validations_montant where demande_id=?
            returning id
            """, Long.class, demandeId, circuit.get("id"), circuit.get("role_id"), minimum, maximum, demandeId);
        workflow.enregistrer(demandeId, "MONTANT_SOUMIS_" + validationId,
                "VALIDATION_MONTANT", "EN_ATTENTE", acteurId, commentaire);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estFavorable(Long demandeId) {
        return jdbc.queryForList("""
            select s.code from achats.validations_montant v
            join achats.statuts_demande s on s.id=v.statut_id
            where v.demande_id=? order by v.numero_tentative desc limit 1
            """, String.class, demandeId).contains("VALIDE");
    }

}
