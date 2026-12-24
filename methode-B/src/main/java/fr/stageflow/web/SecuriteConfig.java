package fr.stageflow.web;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Tout est fermé aux visiteurs, sauf la connexion et le style. Les rôles sont vérifiés par les services. */
@Configuration
@EnableMethodSecurity
public class SecuriteConfig {

    private static final String CONNEXION = "/connexion";

    @Bean
    SecurityFilterChain filtres(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(acces -> acces
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(CONNEXION, "/style.css").permitAll()
                        .anyRequest().authenticated())
                .formLogin(formulaire -> formulaire
                        .loginPage(CONNEXION)
                        .usernameParameter("identifiant")
                        .passwordParameter("motDePasse")
                        .failureUrl(CONNEXION + "?erreur"))
                .logout(deconnexion -> deconnexion
                        .logoutUrl("/deconnexion")
                        .logoutSuccessUrl(CONNEXION + "?deconnexion"))
                .build();
    }

    @Bean
    PasswordEncoder encodeurDeMotDePasse() {
        return new BCryptPasswordEncoder();
    }
}
