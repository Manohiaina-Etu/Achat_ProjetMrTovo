package mg.entreprise.gestionachats.service.integration;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class ConsultationBudgetService implements ConsultationBudgetPort {
    private final JdbcTemplate jdbc;

    public ConsultationBudgetService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> consulter(Long centreCoutId) {
        return jdbc.queryForList("select * from achats.v_budget_centres_cout where id=?", centreCoutId);
    }
}
