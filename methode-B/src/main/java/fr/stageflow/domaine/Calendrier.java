package fr.stageflow.domaine;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Le jour d'une action, à l'heure de Paris : une date limite se compare à ce jour (D-37). */
public final class Calendrier {

    public static final ZoneId FUSEAU = ZoneId.of("Europe/Paris");

    private Calendrier() {
        // Méthodes de classe seulement.
    }

    public static LocalDate jour(Instant instant) {
        return LocalDate.ofInstant(instant, FUSEAU);
    }
}
