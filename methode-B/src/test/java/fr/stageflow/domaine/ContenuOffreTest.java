package fr.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ContenuOffreTest {

    @ParameterizedTest
    @CsvSource({"1,1", "52,50"})
    @DisplayName("CA-02.1 – T-02.2 : durée et postes aux limites sont acceptés")
    void accepteLesNombresAuxLimites(int duree, int postes) {
        assertThatCode(() -> new ContenuOffre("t", "d", duree, "l", postes)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"0,1", "53,1", "1,0", "1,51"})
    @DisplayName("CA-02.3 – T-02.2 : durée et postes hors limites sont refusés")
    void refuseLesNombresHorsLimites(int duree, int postes) {
        refuse("t", "d", duree, "l", postes);
    }

    @ParameterizedTest
    @CsvSource({"150,5000,100", "1,1,1"})
    @DisplayName("CA-02.1 – T-02.2 : les textes aux longueurs limites sont acceptés")
    void accepteLesLongueursLimites(int titre, int description, int lieu) {
        assertThatCode(() -> new ContenuOffre("t".repeat(titre), "d".repeat(description), 1, "l".repeat(lieu), 1))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"151,1,1", "1,5001,1", "1,1,101"})
    @DisplayName("CA-02.3 – T-02.2 : un caractère de trop est refusé")
    void refuseLesTextesTropLongs(int titre, int description, int lieu) {
        refuse("t".repeat(titre), "d".repeat(description), 1, "l".repeat(lieu), 1);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  ", "\n"})
    @DisplayName("CA-02.3 – T-02.2 : un texte absent ou blanc est refusé")
    void refuseLesTextesVides(String vide) {
        refuse(vide, "d", 1, "l", 1);
        refuse("t", vide, 1, "l", 1);
        refuse("t", "d", 1, vide, 1);
    }

    private static void refuse(String titre, String description, int duree, String lieu, int postes) {
        assertThatThrownBy(() -> new ContenuOffre(titre, description, duree, lieu, postes))
                .isInstanceOf(RegleNonRespecteeException.class);
    }
}
