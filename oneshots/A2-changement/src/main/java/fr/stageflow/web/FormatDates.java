package fr.stageflow.web;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatage des dates pour les vues ({@code ${@dates.format(instant)}}).
 */
@Component("dates")
public class FormatDates {

    private static final DateTimeFormatter FORMAT_JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.FRANCE);

    private final DateTimeFormatter formateur;
    private final Clock horloge;

    public FormatDates(Clock horloge) {
        this.horloge = horloge;
        this.formateur = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm", Locale.FRANCE)
                .withZone(horloge.getZone());
    }

    public String format(Instant instant) {
        return instant == null ? "" : formateur.format(instant);
    }

    /** Formate une date (jour) : {@code 31/01/2027}. */
    public String jour(LocalDate date) {
        return date == null ? "" : FORMAT_JOUR.format(date);
    }

    /** Date du jour selon l'horloge de l'application. */
    public LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }
}
