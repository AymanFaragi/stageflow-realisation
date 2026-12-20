package fr.stageflow.web;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatage des dates pour les vues ({@code ${@dates.format(instant)}}).
 */
@Component("dates")
public class FormatDates {

    private final DateTimeFormatter formateur;

    public FormatDates(Clock horloge) {
        this.formateur = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm", Locale.FRANCE)
                .withZone(horloge.getZone());
    }

    public String format(Instant instant) {
        return instant == null ? "" : formateur.format(instant);
    }
}
