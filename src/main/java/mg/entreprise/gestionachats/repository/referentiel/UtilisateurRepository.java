package mg.entreprise.gestionachats.repository.referentiel;

import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = {"role", "departement"})
    java.util.Optional<Utilisateur> findByNomUtilisateur(String login);
}
