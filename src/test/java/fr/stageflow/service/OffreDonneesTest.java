package fr.stageflow.service;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unit")
class OffreDonneesTest {

    @Test
    void donneesValides() {
        OffreDonnees d = new OffreDonnees(" Titre ", " Desc ", 1L, 1, " Lyon ", 50);
        assertThatCode(d::valider).doesNotThrowAnyException();
        assertThat(d.titre()).isEqualTo("Titre");
        assertThat(d.lieu()).isEqualTo("Lyon");
    }

    @Test
    void champsObligatoiresEtBornes() {
        assertInvalide(new OffreDonnees(null, "d", 1L, 4, "l", 1), "titre");
        assertInvalide(new OffreDonnees("t", " ", 1L, 4, "l", 1), "description");
        assertInvalide(new OffreDonnees("t", "d", 1L, 4, "", 1), "lieu");
        assertInvalide(new OffreDonnees("t", "d", null, 4, "l", 1), "filière");
        assertInvalide(new OffreDonnees("t", "d", 1L, 0, "l", 1), "durée");
        assertInvalide(new OffreDonnees("t", "d", 1L, 53, "l", 1), "durée");
        assertInvalide(new OffreDonnees("t", "d", 1L, null, "l", 1), "durée");
        assertInvalide(new OffreDonnees("t", "d", 1L, 4, "l", 0), "postes");
        assertInvalide(new OffreDonnees("t", "d", 1L, 4, "l", 51), "postes");
        assertInvalide(new OffreDonnees("x".repeat(151), "d", 1L, 4, "l", 1), "titre");
    }

    private static void assertInvalide(OffreDonnees donnees, String extrait) {
        assertThatThrownBy(donnees::valider).isInstanceOf(RegleMetierException.class)
                .hasMessageContaining(extrait.substring(1));
    }
}
