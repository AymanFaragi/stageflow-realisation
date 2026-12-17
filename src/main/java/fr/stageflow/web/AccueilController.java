package fr.stageflow.web;

import fr.stageflow.application.UtilisateurConnecte;
import fr.stageflow.domaine.Role;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccueilController {

    private static final String ERREUR = "erreur";

    /** L'étudiant est envoyé aux offres, avec le message d'erreur éventuel que l'accueil a reçu. */
    @GetMapping("/")
    public String accueil(@AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele,
            RedirectAttributes redirection) {
        if (utilisateur.getRole() != Role.ETUDIANT) {
            return "accueil";
        }
        Object erreur = modele.getAttribute(ERREUR);
        if (erreur != null) {
            redirection.addFlashAttribute(ERREUR, erreur);
        }
        return "redirect:/offres";
    }

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }
}
