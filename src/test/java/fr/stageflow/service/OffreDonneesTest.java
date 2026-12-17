package fr.stageflow.service;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unit")
class OffreDonneesTest {

    @Test
    void donneesValides() {
        OffreDonnees d = new OffreDonnees(" Titre ", " Desc ", 1L, 1, " Lyon ", 50, null);
        assertThatCode(d::valider).doesNotThrowAnyException();
        assertThat(d.titre()).isEqualTo("Titre");
        assertThat(d.lieu()).isEqualTo("Lyon");
    }

    @Test
    void laDateLimiteEstFacultativeSurUnBrouillon() {
        LocalDate limite = LocalDate.of(2026, 6, 30);
        OffreDonnees avecDate = new OffreDonnees("t", "d", 1L, 4, "l", 1, limite);
        assertThatCode(avecDate::valider).doesNotThrowAnyException();
        assertThat(avecDate.dateLimite()).isEqualTo(limite);
    }

    @Test
    void champsObligatoiresEtBornes() {
        assertInvalide(new OffreDonnees(null, "d", 1L, 4, "l", 1, null), "titre");
        assertInvalide(new OffreDonnees("t", " ", 1L, 4, "l", 1, null), "description");
        assertInvalide(new OffreDonnees("t", "d", 1L, 4, "", 1, null), "lieu");
        assertInvalide(new OffreDonnees("t", "d", null, 4, "l", 1, null), "filière");
        assertInvalide(new OffreDonnees("t", "d", 1L, 0, "l", 1, null), "durée");
        assertInvalide(new OffreDonnees("t", "d", 1L, 53, "l", 1, null), "durée");
        assertInvalide(new OffreDonnees("t", "d", 1L, null, "l", 1, null), "durée");
        assertInvalide(new OffreDonnees("t", "d", 1L, 4, "l", 0, null), "postes");
        assertInvalide(new OffreDonnees("t", "d", 1L, 4, "l", 51, null), "postes");
        assertInvalide(new OffreDonnees("x".repeat(151), "d", 1L, 4, "l", 1, null), "titre");
    }

    private static void assertInvalide(OffreDonnees donnees, String extrait) {
        assertThatThrownBy(donnees::valider).isInstanceOf(RegleMetierException.class)
                .hasMessageContaining(extrait.substring(1));
    }
}
