package fr.stageflow.domain;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unitaire")
class StatutCandidatureTest {

    @ParameterizedTest(name = "{0} → {1} : {2}")
    @CsvSource({
            "SOUMISE, EN_ETUDE, true",
            "SOUMISE, RETENUE, false",
            "SOUMISE, RETIREE, true",
            "EN_ETUDE, RETENUE, true",
            "EN_ETUDE, REFUSEE, true",
            "EN_ETUDE, ACCEPTEE, false",
            "RETENUE, ACCEPTEE, true",
            "RETENUE, EN_ETUDE, false",
            "REFUSEE, EN_ETUDE, false",
            "ACCEPTEE, RETIREE, false",
            "RETIREE, SOUMISE, false"
    })
    void respecteLeCycleDeVie(StatutCandidature depart, StatutCandidature cible, boolean autorise) {
        assertThat(depart.peutPasserA(cible)).isEqualTo(autorise);
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "EN_ETUDE", "RETENUE"})
    void lesStatutsEnCoursSontActifs(StatutCandidature statut) {
        assertThat(statut.isActif()).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"REFUSEE", "RETIREE", "ACCEPTEE"})
    void lesStatutsFinauxNeSontPasActifs(StatutCandidature statut) {
        assertThat(statut.isActif()).isFalse();
        assertThat(statut.suivantsAutorises()).isEmpty();
    }

    @Test
    void cibleNulleRefusee() {
        assertThat(StatutCandidature.SOUMISE.peutPasserA(null)).isFalse();
        assertThat(StatutCandidature.actifs()).hasSize(3);
        assertThat(StatutCandidature.EN_ETUDE.getLibelle()).isEqualTo("En étude");
    }
}
