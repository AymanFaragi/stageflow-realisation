package fr.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TauxDePlacementTest {

    @ParameterizedTest
    @CsvSource({"1, 3, 33.3", "0, 1, 0.0", "4, 4, 100.0"})
    @DisplayName("CA-08.1, CA-08.2 – T-08.1 : le taux est le pourcentage d'étudiants placés, à une décimale")
    void calculeLeTaux(long places, long etudiants, String attendu) {
        assertThat(TauxDePlacement.calculer(places, etudiants)).contains(new BigDecimal(attendu));
    }

    @Test
    @DisplayName("CA-08.2 – T-08.1 : sans étudiant, il n'y a pas de taux")
    void sansEtudiant() {
        assertThat(TauxDePlacement.calculer(0, 0)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"1, 400, 0.3", "1, 401, 0.2", "1, 6, 16.7"})
    @DisplayName("CA-08.1 – T-08.2 : le taux est arrondi au dixième le plus proche, 0,05 vers le haut")
    void arrondit(long places, long etudiants, String attendu) {
        assertThat(TauxDePlacement.calculer(places, etudiants)).contains(new BigDecimal(attendu));
    }
}
