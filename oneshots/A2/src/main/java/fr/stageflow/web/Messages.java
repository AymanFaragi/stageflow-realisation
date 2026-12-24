package fr.stageflow.web;

import fr.stageflow.service.RegleMetierException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Exécution d'une action utilisateur avec message de confirmation ou d'erreur (affiché après redirection).
 */
final class Messages {

    static final String SUCCES = "succes";
    static final String ERREUR = "erreur";
    static final String CONFLIT = "Les données ont été modifiées entre-temps, veuillez réessayer.";

    private Messages() {
    }

    static void executer(RedirectAttributes attributs, Runnable action, String messageSucces) {
        try {
            action.run();
            attributs.addFlashAttribute(SUCCES, messageSucces);
        } catch (RegleMetierException e) {
            attributs.addFlashAttribute(ERREUR, e.getMessage());
        } catch (OptimisticLockingFailureException e) {
            attributs.addFlashAttribute(ERREUR, CONFLIT);
        }
    }
}
