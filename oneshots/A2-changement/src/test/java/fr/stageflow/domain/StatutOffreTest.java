package fr.stageflow.domain;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unitaire")
class StatutOffreTest {

    @ParameterizedTest(name = "{0} → {1} : {2}")
    @CsvSource({
            "BROUILLON, SOUMISE, true",
            "BROUILLON, PUBLIEE, false",
            "BROUILLON, POURVUE, false",
            "SOUMISE, PUBLIEE, true",
            "SOUMISE, BROUILLON, true",
            "SOUMISE, POURVUE, false",
            "PUBLIEE, POURVUE, true",
            "PUBLIEE, BROUILLON, false",
            "PUBLIEE, SOUMISE, false",
            "POURVUE, PUBLIEE, false",
            "POURVUE, BROUILLON, false"
    })
    void respecteLeCycleDeVie(StatutOffre depart, StatutOffre cible, boolean autorise) {
        assertThat(depart.peutPasserA(cible)).isEqualTo(autorise);
    }

    @Test
    void refuseUneCibleNulle() {
        assertThat(StatutOffre.BROUILLON.peutPasserA(null)).isFalse();
    }

    @Test
    void fournitUnLibelleFrancais() {
        assertThat(StatutOffre.PUBLIEE.getLibelle()).isEqualTo("Publiée");
        assertThat(StatutOffre.POURVUE.suivantsAutorises()).isEmpty();
    }
}
