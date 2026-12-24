package fr.stageflow.web;

import fr.stageflow.application.ObjetIntrouvableException;
import fr.stageflow.application.UtilisateurConnecte;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.ZoneId;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Ce qui est commun à toutes les pages : la personne connectée, affichée en en-tête, et les réponses aux erreurs. */
@ControllerAdvice
public class ReglagesCommuns {

    private static final String ERREUR = "erreur";
    private static final String VERS_ACCUEIL = "redirect:/";
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    @ModelAttribute("utilisateur")
    public UtilisateurConnecte utilisateur(@AuthenticationPrincipal UtilisateurConnecte utilisateur) {
        return utilisateur;
    }

    /** Les dates sont affichées à l'heure de Paris (D-29). */
    @ModelAttribute("fuseau")
    public ZoneId fuseau() {
        return PARIS;
    }

    @ExceptionHandler(ObjetIntrouvableException.class)
    public void objetIntrouvable(HttpServletResponse reponse) throws IOException {
        reponse.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    /** Une autre personne a gardé l'objet verrouillé trop longtemps : rien n'est enregistré (D-16). */
    @ExceptionHandler(PessimisticLockingFailureException.class)
    public String objetOccupe(RedirectAttributes redirection) {
        redirection.addFlashAttribute(ERREUR,
                "Une autre personne agit sur le même objet. Rien n’a été enregistré. Réessayez dans un instant.");
        return VERS_ACCUEIL;
    }

    /** La base refuse un doublon que les règles n'ont pas pu voir (I-03). Le détail est dans le journal technique. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String doublon(RedirectAttributes redirection) {
        redirection.addFlashAttribute(ERREUR,
                "Cette action a déjà été enregistrée. Rien n’a été ajouté. Vérifiez l’état actuel avant de réessayer.");
        return VERS_ACCUEIL;
    }
}
