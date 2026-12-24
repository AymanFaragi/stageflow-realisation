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

/** L'étudiant accepte un stage. Qu'il réussisse ou non, il revient à ses candidatures, qu'il peut toujours lire. */
@Controller
public class AcceptationController {

    private static final String VERS_CANDIDATURES = "redirect:/candidatures";

    private final CandidatureService candidatures;

    public AcceptationController(CandidatureService candidatures) {
        this.candidatures = candidatures;
    }

    @PostMapping("/candidatures/{id}/accepter")
    public String accepter(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte etudiant,
            RedirectAttributes redirection) {
        candidatures.accepter(id, etudiant);
        redirection.addFlashAttribute("confirmation",
                "Stage accepté. Vos autres candidatures en cours ont été retirées.");
        return VERS_CANDIDATURES;
    }

    @ExceptionHandler(RegleNonRespecteeException.class)
    public String expliquer(RegleNonRespecteeException refus, RedirectAttributes redirection) {
        redirection.addFlashAttribute("erreur", refus.getMessage());
        return VERS_CANDIDATURES;
    }
}
