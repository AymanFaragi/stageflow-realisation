package fr.stageflow.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Met la date du jour (selon l'horloge de l'application) à disposition des vues, pour signaler
 * les offres dont la date limite de candidature est passée.
 */
@ControllerAdvice
public class DateDuJour {

    private final Clock horloge;

    public DateDuJour(Clock horloge) {
        this.horloge = horloge;
    }

    @ModelAttribute("aujourdhui")
    public LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
