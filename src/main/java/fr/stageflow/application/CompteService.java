package fr.stageflow.application;

import fr.stageflow.persistance.UtilisateurRepository;
import java.util.Locale;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Charge le compte au moment de la connexion. */
@Service
public class CompteService implements UserDetailsService {

    private final UtilisateurRepository utilisateurs;

    public CompteService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant.toLowerCase(Locale.ROOT))
                .map(UtilisateurConnecte::new)
                .orElseThrow(() -> new UsernameNotFoundException("Identifiant inconnu"));
    }
}
