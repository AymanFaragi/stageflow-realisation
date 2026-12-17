package fr.stageflow.web;

import fr.stageflow.application.CandidatureService;
import fr.stageflow.application.UtilisateurConnecte;
import fr.stageflow.domaine.RegleNonRespecteeException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** L'étudiant retire une candidature. Il revient à ses candidatures, qui affichent le nombre d'actives. */
@Controller
public class RetraitController {

    private static final String VERS_CANDIDATURES = "redirect:/candidatures";

    private final CandidatureService candidatures;

    public RetraitController(CandidatureService candidatures) {
        this.candidatures = candidatures;
    }

    @PostMapping("/candidatures/{id}/retirer")
    public String retirer(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte etudiant,
            RedirectAttributes redirection) {
        candidatures.retirer(id, etudiant);
        redirection.addFlashAttribute("confirmation", "Candidature retirée. Elle ne compte plus parmi vos "
                + "candidatures actives.");
        return VERS_CANDIDATURES;
    }

    @ExceptionHandler(RegleNonRespecteeException.class)
    public String expliquer(RegleNonRespecteeException refus, RedirectAttributes redirection) {
        redirection.addFlashAttribute("erreur", refus.getMessage());
        return VERS_CANDIDATURES;
    }
}
