package fr.stageflow.web;

import fr.stageflow.application.ObjetIntrouvableException;
import fr.stageflow.application.UtilisateurConnecte;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Ce qui est commun à toutes les pages : la personne connectée, affichée en en-tête, et la réponse 404. */
@ControllerAdvice
public class ReglagesCommuns {

    @ModelAttribute("utilisateur")
    public UtilisateurConnecte utilisateur(@AuthenticationPrincipal UtilisateurConnecte utilisateur) {
        return utilisateur;
    }

    @ExceptionHandler(ObjetIntrouvableException.class)
    public void objetIntrouvable(HttpServletResponse reponse) throws IOException {
        reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
    }
}
