package fr.stageflow.web;

import fr.stageflow.domain.TransitionInterditeException;
import fr.stageflow.service.RegleMetierException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Exécute une action métier déclenchée par un formulaire et place un message de réussite
 * ou d'erreur dans les attributs « flash » affichés après redirection.
 * Les refus d'accès et ressources introuvables ne sont pas interceptés ici : ils sont
 * traités par {@link GestionErreurs}.
 */
final class Actions {

    static final String SUCCES = "succes";
    static final String ERREUR = "erreur";

    private Actions() {
    }

    /** @return le résultat de l'action, ou vide si elle a été refusée par une règle métier */
    static <T> Optional<T> executer(RedirectAttributes flash, String messageSucces, Supplier<T> action) {
        try {
            T resultat = action.get();
            flash.addFlashAttribute(SUCCES, messageSucces);
            return Optional.ofNullable(resultat);
        } catch (RegleMetierException | TransitionInterditeException e) {
            flash.addFlashAttribute(ERREUR, e.getMessage());
        } catch (ObjectOptimisticLockingFailureException e) {
            flash.addFlashAttribute(ERREUR,
                    "Les données ont été modifiées entre-temps par un autre utilisateur. Veuillez réessayer.");
        }
        return Optional.empty();
    }
}
