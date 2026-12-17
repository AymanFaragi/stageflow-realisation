package fr.stageflow.domaine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/** Le taux de placement d'une filière (D-20, `donnees.md` § 5). */
public final class TauxDePlacement {

    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    private TauxDePlacement() {
    }

    /**
     * 100 × étudiants placés ÷ étudiants, arrondi au dixième le plus proche, 0,05 vers le haut. Sans étudiant, il n'y
     * a pas de taux.
     */
    public static Optional<BigDecimal> calculer(long places, long etudiants) {
        if (etudiants == 0) {
            return Optional.empty();
        }
        return Optional.of(CENT.multiply(BigDecimal.valueOf(places))
                .divide(BigDecimal.valueOf(etudiants), 1, RoundingMode.HALF_UP));
    }
}
