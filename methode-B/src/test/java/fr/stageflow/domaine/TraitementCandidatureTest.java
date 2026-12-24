package fr.stageflow.domaine;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutCandidature.REFUSEE;
import static fr.stageflow.domaine.StatutCandidature.RETENUE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.util.ReflectionTestUtils;

class TraitementCandidatureTest {

    private static final Instant ENVOI = Instant.parse("2026-12-10T09:00:00Z");
    private static final Instant DECISION = Instant.parse("2026-12-12T15:30:00Z");

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Entreprise novatek = avecId(new Entreprise("Novatek"), 3L);
    private final Utilisateur lina =
            new Utilisateur("lina.morel", "Lina", "Morel", "hache", Role.ETUDIANT, informatique, null);
    private final Utilisateur hugo =
            new Utilisateur("hugo.bernard", "Hugo", "Bernard", "hache", Role.ETUDIANT, informatique, null);
    private final Utilisateur nadia =
            new Utilisateur("nadia.leroux", "Nadia", "Leroux", "hache", Role.TUTEUR, null, novatek);

    /** Une action du tuteur, et le statut qu'elle exige. */
    enum Action {
        METTRE_EN_ETUDE(SOUMISE, EN_ETUDE, Candidature::mettreEnEtude),
        RETENIR(EN_ETUDE, RETENUE, Candidature::retenir),
        REFUSER(EN_ETUDE, REFUSEE, Candidature::refuser);

        final StatutCandidature depart;
        final StatutCandidature arrivee;
        final Geste geste;

        Action(StatutCandidature depart, StatutCandidature arrivee, Geste geste) {
            this.depart = depart;
            this.arrivee = arrivee;
            this.geste = geste;
        }
    }

    @FunctionalInterface
    interface Geste {
        void faire(Candidature candidature, Utilisateur auteur, Instant date);
    }

    @ParameterizedTest
    @EnumSource(Action.class)
    @DisplayName("CA-05.1 – T-05.1 : chaque passage permis change le statut et ajoute une ligne d'historique")
    void faitAvancer(Action action) {
        Candidature candidature = dansLeStatut(action.depart, offre(2));
        int lignes = candidature.getHistorique().size();

        action.geste.faire(candidature, nadia, DECISION);

        assertThat(candidature.getStatut()).isEqualTo(action.arrivee);
        assertThat(candidature.getHistorique()).hasSize(lignes + 1).last().satisfies(ligne -> {
            assertThat(ligne.getAuteur()).isSameAs(nadia);
            assertThat(ligne.getDateHeure()).isEqualTo(DECISION);
            assertThat(ligne.getAncienStatut()).isEqualTo(action.depart);
            assertThat(ligne.getNouveauStatut()).isEqualTo(action.arrivee);
        });
    }

    static Stream<Arguments> passagesInterdits() {
        List<Arguments> cas = new ArrayList<>();
        for (Action action : Action.values()) {
            for (StatutCandidature statut : StatutCandidature.values()) {
                if (statut != action.depart) {
                    cas.add(Arguments.of(action, statut));
                }
            }
        }
        return cas.stream();
    }

    @ParameterizedTest
    @MethodSource("passagesInterdits")
    @DisplayName("CA-05.3 – T-05.2 : un passage interdit est refusé avec un message, sans rien changer (D-10)")
    void refuseLePassage(Action action, StatutCandidature statut) {
        Candidature candidature = dansLeStatut(statut, offre(2));
        List<ChangementCandidature> avant = List.copyOf(candidature.getHistorique());

        assertThatThrownBy(() -> action.geste.faire(candidature, nadia, DECISION))
                .isInstanceOf(RegleNonRespecteeException.class)
                .hasMessageContaining(action.depart == SOUMISE ? "soumise" : "en étude");

        assertThat(candidature.getStatut()).isEqualTo(statut);
        assertThat(candidature.getHistorique()).containsExactlyElementsOf(avant);
    }

    @Test
    @DisplayName("CA-05.2 – T-05.3 : le nombre de postes ne limite pas les candidatures retenues (D-09)")
    void retientPlusQueLesPostes() {
        Offre unPoste = offre(1);
        Candidature deLina = dansLeStatut(RETENUE, unPoste);
        Candidature deHugo = Candidature.envoyer(hugo, unPoste, "Lettre", List.of(), ENVOI);
        deHugo.mettreEnEtude(nadia, DECISION);

        deHugo.retenir(nadia, DECISION);

        assertThat(List.of(deLina.getStatut(), deHugo.getStatut())).containsOnly(RETENUE);
        assertThat(unPoste.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
    }

    @ParameterizedTest
    @EnumSource(StatutCandidature.class)
    @DisplayName("CA-05.1 – T-05.5 : seule une soumise peut être mise en étude, seule une en étude décidée")
    void indiqueLesActionsPossibles(StatutCandidature statut) {
        Candidature candidature = dansLeStatut(statut, offre(2));

        assertThat(candidature.peutEtreMiseEnEtude()).isEqualTo(statut == SOUMISE);
        assertThat(candidature.peutEtreDecidee()).isEqualTo(statut == EN_ETUDE);
    }

    /** Soumise, en étude, retenue et refusée sont atteintes par les vraies actions ; les autres sont écrites. */
    private Candidature dansLeStatut(StatutCandidature statut, Offre visee) {
        Candidature candidature = Candidature.envoyer(lina, visee, "Lettre", List.of(), ENVOI);
        switch (statut) {
            case SOUMISE -> {
                // Statut de l'envoi.
            }
            case EN_ETUDE -> candidature.mettreEnEtude(nadia, ENVOI);
            case RETENUE -> {
                candidature.mettreEnEtude(nadia, ENVOI);
                candidature.retenir(nadia, ENVOI);
            }
            case REFUSEE -> {
                candidature.mettreEnEtude(nadia, ENVOI);
                candidature.refuser(nadia, ENVOI);
            }
            default -> ReflectionTestUtils.setField(candidature, "statut", statut);
        }
        return candidature;
    }

    private Offre offre(int postes) {
        return avecId(new Offre(new ContenuOffre("Développeur Java", "Projet", 12, "Orléans", postes), informatique,
                novatek, StatutOffre.PUBLIEE), 10L);
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
