package fr.stageflow.web;

import fr.stageflow.domain.Utilisateur;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Connexion et redirection vers l'espace du rôle de l'utilisateur.
 */
@Controller
public class AccueilController {

    @GetMapping("/connexion")
    public String connexion(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "connexion";
    }

    @GetMapping("/")
    public String accueil(Utilisateur acteur) {
        return switch (acteur.getRole()) {
            case ETUDIANT -> "redirect:/etudiant/offres";
            case TUTEUR -> "redirect:/tuteur/offres";
            case RESPONSABLE -> "redirect:/responsable/tableau-de-bord";
        };
    }

    @GetMapping("/acces-refuse")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesRefuse() {
        return "error/403";
    }
}
