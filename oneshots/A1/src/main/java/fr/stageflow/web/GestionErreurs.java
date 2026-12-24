package fr.stageflow.web;

import fr.stageflow.domain.TransitionInterditeException;
import fr.stageflow.service.AccesRefuseException;
import fr.stageflow.service.RegleMetierException;
import fr.stageflow.service.RessourceIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

/** Traduit les exceptions métier en pages d'erreur en français, avec le bon code HTTP. */
@ControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(AccesRefuseException.class)
    public ModelAndView accesRefuse() {
        return vue("error/403", HttpStatus.FORBIDDEN, null);
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ModelAndView introuvable() {
        return vue("error/404", HttpStatus.NOT_FOUND, null);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ModelAndView requeteInvalide() {
        return vue("error/400", HttpStatus.BAD_REQUEST, "La requête est invalide.");
    }

    @ExceptionHandler({RegleMetierException.class, TransitionInterditeException.class})
    public ModelAndView regleMetier(RuntimeException e) {
        return vue("error/400", HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    private static ModelAndView vue(String nom, HttpStatus statut, String message) {
        ModelAndView mav = new ModelAndView(nom);
        mav.setStatus(statut);
        mav.addObject("message", message);
        return mav;
    }
}
