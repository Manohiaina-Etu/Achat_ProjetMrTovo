package mg.entreprise.gestionachats.config;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.servlet.DispatcherType;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
            .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
            .requestMatchers("/connexion","/css/**","/js/**","/images/**","/error").permitAll()
            .requestMatchers("/demandes","/demandes/**").hasAnyRole("DEMANDEUR","DIRECTION")
            .requestMatchers("/achats/**").hasRole("SERVICE_ACHAT")
            .requestMatchers("/finance/**").hasRole("FINANCE")
            .requestMatchers("/comptable/**").hasRole("COMPTABLE")
            .requestMatchers(HttpMethod.POST, "/api/comptabilite/paiements").hasRole("FINANCE")
            .requestMatchers("/api/comptabilite/**").hasRole("COMPTABLE")
            .requestMatchers("/magasin/**").hasRole("MAGASIN")
            .requestMatchers("/direction/**","/departements","/departements/**","/categories-besoin/**","/referentiels/**").hasRole("DIRECTION")
            .requestMatchers("/").authenticated().anyRequest().authenticated())
            .sessionManagement(s -> s.sessionFixation(f -> f.changeSessionId()))
            .formLogin(f -> f.loginPage("/connexion").loginProcessingUrl("/connexion").usernameParameter("nomUtilisateur")
                .successHandler((req,res,auth) -> {
                    String role = req.getParameter("role");
                    if (role != null && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_" + role))) {
                        org.springframework.security.core.context.SecurityContextHolder.clearContext();
                        var session = req.getSession(false);
                        if (session != null) session.invalidate();
                        res.sendRedirect(req.getContextPath()+"/connexion?erreur");
                        return;
                    }
                    res.sendRedirect(req.getContextPath()+RoleNavigation.accueil(auth));
                }).failureUrl("/connexion?erreur").permitAll())
            .logout(l -> l.logoutUrl("/deconnexion").logoutSuccessUrl("/connexion?deconnecte").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .exceptionHandling(e -> e.accessDeniedPage("/errors/403"));
        return http.build();
    }
}
