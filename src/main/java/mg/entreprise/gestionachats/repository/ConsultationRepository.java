package mg.entreprise.gestionachats.repository;

import java.util.List;
import java.util.Map;
import mg.entreprise.gestionachats.common.exception.ResourceNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ConsultationRepository {
    private final JdbcTemplate jdbc;

    public ConsultationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> liste(String sql, Object... args) {
        return jdbc.queryForList(sql, args);
    }

    public Map<String, Object> un(String sql, Object... args) {
        var rows = liste(sql, args);
        if (rows.isEmpty()) throw new ResourceNotFoundException("Enregistrement introuvable");
        return rows.get(0);
    }
}
