package fr.stageflow.web;

import fr.stageflow.application.UtilisateurConnecte;
import fr.stageflow.domaine.Role;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {

    @GetMapping("/")
    public String accueil(@AuthenticationPrincipal UtilisateurConnecte utilisateur) {
        return utilisateur.getRole() == Role.ETUDIANT ? "redirect:/offres" : "accueil";
    }

    @GetMapping("/connexion")
    public String connexion() {
        return "connexion";
    }
}
