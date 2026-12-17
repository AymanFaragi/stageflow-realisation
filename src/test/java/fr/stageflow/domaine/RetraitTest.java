package fr.stageflow.domaine;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutCandidature.RETIREE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.test.util.ReflectionTestUtils;

class RetraitTest {

    private static final Instant ENVOI = Instant.parse("2026-12-10T09:00:00Z");
    private static final Instant RETRAIT = Instant.parse("2026-12-15T16:40:00Z");

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Entreprise novatek = avecId(new Entreprise("Novatek"), 3L);
    private final Utilisateur lina = avecId(
            new Utilisateur("lina.morel", "Lina", "Morel", "hache", Role.ETUDIANT, informatique, null), 20L);
    private final Utilisateur paul =
            new Utilisateur("paul.garnier", "Paul", "Garnier", "hache", Role.TUTEUR, null, novatek);

    private long prochainId = 100;

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "EN_ETUDE"})
    @DisplayName("CA-07.1 – T-07.1 : Lina retire une candidature soumise ou en étude ; l'historique l'indique")
    void retire(StatutCandidature statut) {
        Candidature candidature = dans(offre(), statut);
        assertThat(candidature.peutEtreRetiree()).isTrue();
        int lignes = candidature.getHistorique().size();

        candidature.retirer(RETRAIT);

        assertThat(candidature.getStatut()).isEqualTo(RETIREE);
        assertThat(candidature.peutEtreRetiree()).isFalse();
        assertThat(candidature.getHistorique()).hasSize(lignes + 1).last().satisfies(ligne -> {
            assertThat(ligne.getAuteur()).isSameAs(lina);
            assertThat(ligne.getDateHeure()).isEqualTo(RETRAIT);
            assertThat(ligne.getAncienStatut()).isEqualTo(statut);
            assertThat(ligne.getNouveauStatut()).isEqualTo(RETIREE);
            assertThat(ligne.isAutomatique()).isFalse();
        });
    }

    @Test
    @DisplayName("CA-07.1 – T-07.2 : avec 5 actives, Lina ne peut candidater ; après un retrait, elle le peut")
    void libereUnePlace() {
        List<Candidature> siennes = new ArrayList<>();
        for (int numero = 0; numero < 4; numero++) {
            siennes.add(dans(offre(), SOUMISE));
        }
        Candidature enEtude = dans(offre(), EN_ETUDE);
        siennes.add(enEtude);
        Offre nouvelle = offre();
        assertThat(Candidature.nombreActives(siennes)).isEqualTo(5);
        assertThat(Candidature.empechement(lina, nouvelle, siennes))
                .hasValueSatisfying(raison -> assertThat(raison).contains("5 candidatures actives"));

        enEtude.retirer(RETRAIT);

        assertThat(Candidature.nombreActives(siennes)).isEqualTo(4);
        assertThat(Candidature.empechement(lina, nouvelle, siennes)).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"RETENUE", "ACCEPTEE", "REFUSEE", "RETIREE"})
    @DisplayName("CA-07.2 – T-07.3 : une candidature retenue, acceptée, refusée ou retirée ne peut être retirée")
    void refuseLeRetrait(StatutCandidature statut) {
        Candidature candidature = dans(offre(), statut);
        List<ChangementCandidature> lignes = List.copyOf(candidature.getHistorique());
        assertThat(candidature.peutEtreRetiree()).isFalse();

        assertThatThrownBy(() -> candidature.retirer(RETRAIT)).isInstanceOf(RegleNonRespecteeException.class)
                .hasMessage("Seule une candidature soumise ou en étude peut être retirée.");

        assertThat(candidature.getStatut()).isEqualTo(statut);
        assertThat(candidature.getHistorique()).containsExactlyElementsOf(lignes);
    }

    /** Soumise, en étude, retenue et refusée sont atteintes par les vraies actions ; les autres sont écrites. */
    private Candidature dans(Offre offre, StatutCandidature statut) {
        Candidature candidature = avecId(Candidature.envoyer(lina, offre, "Lettre", new ArrayList<>(), ENVOI),
                prochainId++);
        switch (statut) {
            case SOUMISE -> {
                // Statut de l'envoi.
            }
            case EN_ETUDE -> candidature.mettreEnEtude(paul, ENVOI);
            case RETENUE -> {
                candidature.mettreEnEtude(paul, ENVOI);
                candidature.retenir(paul, ENVOI);
            }
            case REFUSEE -> {
                candidature.mettreEnEtude(paul, ENVOI);
                candidature.refuser(paul, ENVOI);
            }
            default -> ReflectionTestUtils.setField(candidature, "statut", statut);
        }
        return candidature;
    }

    private Offre offre() {
        return avecId(new Offre(new ContenuOffre("Offre " + prochainId, "Projet", 12, "Orléans", 1),
                informatique, novatek, StatutOffre.PUBLIEE), prochainId++);
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
