package fr.stageflow.domain;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unit")
class StatutsTest {

    @ParameterizedTest(name = "{0} -> {1} : {2}")
    @CsvSource({
            "BROUILLON, SOUMISE, true",
            "BROUILLON, PUBLIEE, false",
            "BROUILLON, POURVUE, false",
            "BROUILLON, BROUILLON, false",
            "SOUMISE, PUBLIEE, true",
            "SOUMISE, BROUILLON, true",
            "SOUMISE, POURVUE, false",
            "PUBLIEE, POURVUE, true",
            "PUBLIEE, BROUILLON, false",
            "PUBLIEE, SOUMISE, false",
            "POURVUE, PUBLIEE, false",
            "POURVUE, BROUILLON, false"
    })
    void cycleDeVieOffre(StatutOffre depart, StatutOffre cible, boolean attendu) {
        assertThat(depart.peutPasserA(cible)).isEqualTo(attendu);
    }

    @Test
    void transitionsCandidature() {
        assertThat(autorisees(StatutCandidature.SOUMISE)).containsExactlyInAnyOrder(
                StatutCandidature.EN_ETUDE, StatutCandidature.RETIREE, StatutCandidature.REFUSEE);
        assertThat(autorisees(StatutCandidature.EN_ETUDE)).containsExactlyInAnyOrder(
                StatutCandidature.RETENUE, StatutCandidature.REFUSEE, StatutCandidature.RETIREE);
        assertThat(autorisees(StatutCandidature.RETENUE)).containsExactlyInAnyOrder(
                StatutCandidature.ACCEPTEE, StatutCandidature.RETIREE, StatutCandidature.REFUSEE);
        assertThat(autorisees(StatutCandidature.REFUSEE)).isEmpty();
        assertThat(autorisees(StatutCandidature.RETIREE)).isEmpty();
        assertThat(autorisees(StatutCandidature.ACCEPTEE)).isEmpty();
    }

    @Test
    void statutsActifs() {
        assertThat(StatutCandidature.SOUMISE.estActif()).isTrue();
        assertThat(StatutCandidature.EN_ETUDE.estActif()).isTrue();
        assertThat(StatutCandidature.RETENUE.estActif()).isTrue();
        assertThat(StatutCandidature.ACCEPTEE.estActif()).isFalse();
        assertThat(StatutCandidature.RETIREE.estActif()).isFalse();
        assertThat(StatutCandidature.REFUSEE.estActif()).isFalse();
    }

    @Test
    void libellesEnFrancais() {
        assertThat(StatutOffre.PUBLIEE.getLibelle()).isEqualTo("Publiée");
        assertThat(StatutCandidature.EN_ETUDE.getLibelle()).isEqualTo("En étude");
        assertThat(Role.RESPONSABLE.getLibelle()).isEqualTo("Responsable de filière");
    }

    private static Set<StatutCandidature> autorisees(StatutCandidature depart) {
        Set<StatutCandidature> resultat = EnumSet.noneOf(StatutCandidature.class);
        for (StatutCandidature cible : StatutCandidature.values()) {
            if (depart.peutPasserA(cible)) {
                resultat.add(cible);
            }
        }
        return resultat;
    }
}
