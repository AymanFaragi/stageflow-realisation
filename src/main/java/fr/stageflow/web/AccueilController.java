package fr.stageflow.web;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Page de connexion et aiguillage vers l'espace correspondant au rôle. */
@Controller
public class AccueilController {

    @GetMapping("/connexion")
    public String connexion(Authentication authentification) {
        if (authentification != null && authentification.isAuthenticated()
                && !(authentification instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "connexion";
    }

    @GetMapping("/")
    public String accueil(Authentication authentification) {
        String role = authentification.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("");
        return switch (role) {
            case "ROLE_ETUDIANT" -> "redirect:/etudiant/offres";
            case "ROLE_TUTEUR" -> "redirect:/tuteur/offres";
            case "ROLE_RESPONSABLE" -> "redirect:/responsable/tableau-de-bord";
            default -> "redirect:/connexion";
        };
    }
}
