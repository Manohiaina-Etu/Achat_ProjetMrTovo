package mg.entreprise.gestionachats.service.auth;

import mg.entreprise.gestionachats.repository.referentiel.UtilisateurRepository;
import mg.entreprise.gestionachats.entity.referentiel.Utilisateur;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.*;
import org.springframework.transaction.annotation.Transactional;
@Service
public class UtilisateurService implements UserDetailsService {
    private final UtilisateurRepository repository;
    public UtilisateurService(UtilisateurRepository repository) { this.repository=repository; }
    @Transactional(readOnly=true)
    public Utilisateur courant(String login) { return repository.findByNomUtilisateur(login).orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu")); }
    @Override @Transactional(readOnly=true)
    public UserDetails loadUserByUsername(String login) {
        Utilisateur u=courant(login);
        return User.withUsername(u.getNomUtilisateur()).password(u.getMotDePasseHash()==null ? "" : u.getMotDePasseHash())
            .roles(u.getRole().getCode()).disabled(!Boolean.TRUE.equals(u.getActif()) || u.getMotDePasseHash()==null).build();
    }
}
