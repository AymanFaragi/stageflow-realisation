package fr.stageflow.domaine;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutCandidature.REFUSEE;
import static fr.stageflow.domaine.StatutCandidature.RETENUE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.stageflow.JeuDeDonnees;
import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class CandidatureTest {

    private static final Instant ENVOI = Instant.parse("2026-12-10T09:00:00Z");
    private static final String LETTRE = "Votre projet m'intéresse.";

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Filiere gestion = avecId(new Filiere("Gestion"), 2L);
    private final Utilisateur lina =
            new Utilisateur("lina.morel", "Lina", "Morel", "hache", Role.ETUDIANT, informatique, null);
    private final Offre offre = offre(10L, StatutOffre.PUBLIEE, informatique);

    @Test
    @DisplayName("CA-04.1 – T-04.1 : avec 4 actives et une refusée, la candidature est soumise et historisée")
    void envoie() {
        List<Candidature> precedentes = precedentes(SOUMISE, EN_ETUDE, RETENUE, SOUMISE, REFUSEE);

        Candidature candidature = Candidature.envoyer(lina, offre, LETTRE, precedentes, ENVOI);

        assertThat(candidature.getStatut()).isEqualTo(SOUMISE);
        assertThat(candidature.getEtudiant()).isSameAs(lina);
        assertThat(candidature.getOffre()).isSameAs(offre);
        assertThat(candidature.getLettre()).isEqualTo(LETTRE);
        assertThat(candidature.getHistorique()).singleElement().satisfies(ligne -> {
            assertThat(ligne.getAuteur()).isSameAs(lina);
            assertThat(ligne.getDateHeure()).isEqualTo(ENVOI);
            assertThat(ligne.getAncienStatut()).isNull();
            assertThat(ligne.getNouveauStatut()).isEqualTo(SOUMISE);
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5000})
    @DisplayName("CA-04.2 – T-04.2 : une lettre de 1 à 5 000 caractères est acceptée")
    void accepteLaLettre(int longueur) {
        String lettre = "l".repeat(longueur);

        assertThat(Candidature.envoyer(lina, offre, lettre, List.of(), ENVOI).getLettre()).isEqualTo(lettre);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " \n\t", "\u2003"})
    @DisplayName("CA-04.2 – T-04.2 : une lettre absente, vide ou blanche est refusée")
    void refuseUneLettreVide(String lettre) {
        refuse(lettre, offre, List.of(), "lettre");
    }

    @Test
    @DisplayName("CA-04.2 – T-04.2 : une lettre de 5 001 caractères est refusée")
    void refuseUneLettreTropLongue() {
        refuse("l".repeat(5001), offre, List.of(), "5000");
    }

    @ParameterizedTest
    @EnumSource(StatutCandidature.class)
    @DisplayName("CA-04.2, CA-06.3 – T-04.3 : seules les candidatures soumises, en étude et retenues sont actives "
            + "(D-04) ; un stage accepté empêche de candidater (D-06)")
    void compteLesActives(StatutCandidature statut) {
        boolean active = List.of(SOUMISE, EN_ETUDE, RETENUE).contains(statut);
        List<Candidature> precedentes = precedentes(SOUMISE, SOUMISE, SOUMISE, SOUMISE, statut);

        assertThat(statut.estActive()).isEqualTo(active);
        if (active) {
            refuse(LETTRE, offre, precedentes, "5 candidatures actives");
        } else if (statut == StatutCandidature.ACCEPTEE) {
            refuse(LETTRE, offre, precedentes, "déjà accepté un stage");
        } else {
            assertThat(Candidature.envoyer(lina, offre, LETTRE, precedentes, ENVOI).getStatut()).isEqualTo(SOUMISE);
        }
    }

    @ParameterizedTest
    @EnumSource(StatutCandidature.class)
    @DisplayName("CA-04.2 – T-04.4 : on ne recandidate jamais à la même offre (D-05)")
    void refuseUneSecondeCandidature(StatutCandidature statut) {
        refuse(LETTRE, offre, List.of(existante(offre, statut)), "déjà candidaté");
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, mode = EnumSource.Mode.EXCLUDE, names = "PUBLIEE")
    @DisplayName("CA-04.2 – T-04.5 : une offre qui n'est pas publiée est refusée (RG-03)")
    void refuseUneOffreNonPubliee(StatutOffre statut) {
        refuse(LETTRE, offre(11L, statut, informatique), List.of(),
                statut == StatutOffre.POURVUE ? "pourvue" : "publiée");
    }

    @Test
    @DisplayName("CA-04.2 – T-04.5 : une offre publiée d'une autre filière est refusée (RG-03)")
    void refuseUneAutreFiliere() {
        refuse(LETTRE, offre(11L, StatutOffre.PUBLIEE, gestion), List.of(), "filière");
    }

    @Test
    @DisplayName("CA-04.2 – T-04.4, T-04.5 : déjà candidaté passe avant offre pourvue, qui passe avant 5 actives")
    void ordonneLesExplications() {
        Offre pourvue = offre(11L, StatutOffre.POURVUE, informatique);
        List<Candidature> cinqActives = precedentes(SOUMISE, SOUMISE, SOUMISE, SOUMISE, SOUMISE);
        List<Candidature> avecCetteOffre =
                Stream.concat(cinqActives.stream(), Stream.of(existante(pourvue, REFUSEE))).toList();

        refuse(LETTRE, pourvue, avecCetteOffre, "déjà candidaté");
        refuse(LETTRE, pourvue, cinqActives, "pourvue");
    }

    private void refuse(String lettre, Offre visee, List<Candidature> precedentes, String explication) {
        assertThatThrownBy(() -> Candidature.envoyer(lina, visee, lettre, precedentes, ENVOI))
                .isInstanceOf(RegleNonRespecteeException.class).hasMessageContaining(explication);
    }

    private List<Candidature> precedentes(StatutCandidature... statuts) {
        return IntStream.range(0, statuts.length)
                .mapToObj(rang -> existante(offre(100L + rang, StatutOffre.PUBLIEE, informatique), statuts[rang]))
                .toList();
    }

    /** Les actions qui mènent à ces statuts n'existent pas encore : le statut est écrit directement. */
    private Candidature existante(Offre visee, StatutCandidature statut) {
        Candidature candidature = new Candidature();
        ReflectionTestUtils.setField(candidature, "etudiant", lina);
        ReflectionTestUtils.setField(candidature, "offre", visee);
        ReflectionTestUtils.setField(candidature, "statut", statut);
        return candidature;
    }

    private static Offre offre(Long id, StatutOffre statut, Filiere filiere) {
        return avecId(JeuDeDonnees.offre("Développeur Java", "Projet", "Orléans", statut, filiere,
                new Entreprise("Novatek")), id);
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
