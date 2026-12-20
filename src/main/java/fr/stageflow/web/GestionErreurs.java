package fr.stageflow.web;

import fr.stageflow.service.RegleMetierException;
import fr.stageflow.service.RessourceIntrouvableException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.ui.Model;

/**
 * Traduction des erreurs en pages en français.
 */
@ControllerAdvice
public class GestionErreurs {

    private static final String VUE_ERREUR = "error/erreur";
    private static final String MESSAGE = "message";

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesRefuse() {
        return "error/403";
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable() {
        return "error/404";
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String requeteInvalide(Model model) {
        model.addAttribute(MESSAGE, "La requête est invalide.");
        return VUE_ERREUR;
    }

    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public String regleMetier(RegleMetierException e, Model model) {
        model.addAttribute(MESSAGE, e.getMessage());
        return VUE_ERREUR;
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflit(Model model) {
        model.addAttribute(MESSAGE, Messages.CONFLIT);
        return VUE_ERREUR;
    }
}
