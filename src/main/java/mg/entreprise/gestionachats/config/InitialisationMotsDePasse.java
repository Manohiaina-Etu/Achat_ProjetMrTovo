package mg.entreprise.gestionachats.config;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
@Component @Profile("initialiser-mots-de-passe")
public class InitialisationMotsDePasse implements CommandLineRunner {
    private final JdbcTemplate jdbc; private final PasswordEncoder encoder; private final Environment env;
    public InitialisationMotsDePasse(JdbcTemplate j, PasswordEncoder p, Environment e) { jdbc=j; encoder=p; env=e; }
    @Override @Transactional public void run(String... args) {
        for (var u:jdbc.queryForList("select id, code from achats.utilisateurs where mot_de_passe_hash is null")) {
            String key="INIT_PASSWORD_"+u.get("code").toString().replace('-', '_');
            String secret=env.getProperty(key);
            if (secret!=null) {
                if (secret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new IllegalArgumentException(key+" : 72 octets maximum pour BCrypt");
                if (secret.length()<12) throw new IllegalArgumentException(key+" : 12 caractères minimum");
                jdbc.update("update achats.utilisateurs set mot_de_passe_hash=? where id=? and mot_de_passe_hash is null",encoder.encode(secret),u.get("id"));
            }
        }
    }
}
