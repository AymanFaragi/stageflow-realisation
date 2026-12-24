package fr.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class DateLimiteTest {

    /** Le 10 mars 2027 à 12 h, heure de Paris. */
    private static final Instant LE_10_MARS = Instant.parse("2027-03-10T11:00:00Z");
    private static final LocalDate VEILLE = LocalDate.of(2027, 3, 9);
    private static final LocalDate JOUR_MEME = LocalDate.of(2027, 3, 10);
    private static final ContenuOffre CONTENU =
            new ContenuOffre("Développeur Java", "Participer à un projet", 12, "Orléans", 1);

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Entreprise novatek = new Entreprise("Novatek");
    private final Utilisateur paul =
            new Utilisateur("paul.garnier", "Paul", "Garnier", "hache", Role.TUTEUR, null, novatek);
    private final Utilisateur claire =
            new Utilisateur("claire.fontaine", "Claire", "Fontaine", "hache", Role.RESPONSABLE, informatique, null);
    private final Utilisateur hugo =
            new Utilisateur("hugo.bernard", "Hugo", "Bernard", "hache", Role.ETUDIANT, informatique, null);

    @ParameterizedTest
    @ValueSource(strings = {"2027-03-10", "2027-04-09"})
    @DisplayName("CA-09.1 – T-09.1 : le 10 mars, un brouillon daté du jour même ou du 9 avril est soumis avec sa date")
    void soumetAvecSaDate(String date) {
        LocalDate dateLimite = LocalDate.parse(date);
        Offre offre = Offre.creer(CONTENU, dateLimite, informatique, paul, LE_10_MARS);

        offre.soumettre(paul, LE_10_MARS);

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        assertThat(offre.getDateLimite()).isEqualTo(dateLimite);
    }

    @Test
    @DisplayName("CA-09.3 – T-09.2 : le 10 mars, un brouillon sans date ou daté du 9 mars n'est pas soumis")
    void refuseUneDateAbsenteOuPassee() {
        Offre sansDate = Offre.creer(CONTENU, null, informatique, paul, LE_10_MARS);
        Offre passee = Offre.creer(CONTENU, VEILLE, informatique, paul, LE_10_MARS);

        assertThatThrownBy(() -> sansDate.soumettre(paul, LE_10_MARS))
                .isInstanceOf(RegleNonRespecteeException.class).hasMessageContaining("date limite");
        assertThatThrownBy(() -> passee.soumettre(paul, LE_10_MARS))
                .isInstanceOf(RegleNonRespecteeException.class).hasMessageContaining("date limite");
        for (Offre offre : List.of(sansDate, passee)) {
            assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
            assertThat(offre.getHistorique()).hasSize(1);
        }
        assertThat(passee.getDateLimite()).isEqualTo(VEILLE);
    }

    @Test
    @DisplayName("CA-09.3 – T-09.3 : un brouillon se crée et se modifie sans date limite ou avec une date passée")
    void brouillonSansContrainte() {
        Offre offre = Offre.creer(CONTENU, null, informatique, paul, LE_10_MARS);
        assertThat(offre.getDateLimite()).isNull();

        offre.modifier(CONTENU, VEILLE, informatique);
        assertThat(offre.getDateLimite()).isEqualTo(VEILLE);
        offre.modifier(CONTENU, informatique);
        assertThat(offre.getDateLimite()).isEqualTo(VEILLE);
        offre.modifier(CONTENU, null, informatique);

        assertThat(offre.getDateLimite()).isNull();
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    @Test
    @DisplayName("CA-09.3 – T-09.4 : le 10 mars, une offre soumise datée du 9 mars n'est pas publiée, du 10 mars oui")
    void publieSelonLaDate() {
        Offre passee = new Offre(CONTENU, VEILLE, informatique, novatek, StatutOffre.SOUMISE);
        Offre duJour = new Offre(CONTENU, JOUR_MEME, informatique, novatek, StatutOffre.SOUMISE);

        assertThatThrownBy(() -> passee.publier(claire, LE_10_MARS))
                .isInstanceOf(RegleNonRespecteeException.class).hasMessageContaining("date limite");
        duJour.publier(claire, LE_10_MARS);

        assertThat(passee.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        assertThat(passee.getHistorique()).isEmpty();
        assertThat(duJour.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        passee.refuser("Date limite passée", claire, LE_10_MARS);
        assertThat(passee.getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    @Test
    @DisplayName("CA-09.2 – T-09.5 : le 10 mars, on ne candidate plus à une offre datée du 9 mars, mais du 10 mars oui")
    void candidatureSelonLaDate() {
        Offre passee = avecId(new Offre(CONTENU, VEILLE, informatique, novatek, StatutOffre.PUBLIEE), 10L);
        Offre duJour = avecId(new Offre(CONTENU, JOUR_MEME, informatique, novatek, StatutOffre.PUBLIEE), 11L);
        List<Candidature> aucune = List.of();

        assertThat(Candidature.empechement(hugo, passee, aucune, LE_10_MARS))
                .hasValueSatisfying(raison -> assertThat(raison).contains("date limite"));
        assertThatThrownBy(() -> Candidature.envoyer(hugo, passee, "Lettre", aucune, LE_10_MARS))
                .isInstanceOf(RegleNonRespecteeException.class).hasMessageContaining("date limite");
        assertThat(Candidature.empechement(hugo, duJour, List.of(), LE_10_MARS)).isEmpty();
        assertThat(Candidature.envoyer(hugo, duJour, "Lettre", new ArrayList<>(), LE_10_MARS).getStatut())
                .isEqualTo(StatutCandidature.SOUMISE);
    }

    @Test
    @DisplayName("CA-09.2 – T-09.5 : une candidature en étude se retient après la date limite de son offre")
    void retientApresLaDate() {
        Offre offre = avecId(new Offre(CONTENU, JOUR_MEME, informatique, novatek, StatutOffre.PUBLIEE), 10L);
        Candidature candidature = Candidature.envoyer(hugo, offre, "Lettre", List.of(), LE_10_MARS);
        Instant lendemain = LE_10_MARS.plusSeconds(24 * 3600);
        candidature.mettreEnEtude(paul, lendemain);

        candidature.retenir(paul, lendemain);

        assertThat(offre.dateLimitePassee(lendemain)).isTrue();
        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.RETENUE);
    }

    @ParameterizedTest
    @CsvSource({
        "2027-03-10T22:59:59Z, 2027-03-10", "2027-03-10T23:00:00Z, 2027-03-11",
        "2027-07-09T21:59:59Z, 2027-07-09", "2027-07-09T22:00:00Z, 2027-07-10"})
    @DisplayName("CA-09.2 – T-09.6 : le jour d'un instant est celui de Paris, en hiver comme en été (D-37)")
    void jourAParis(String instant, String jour) {
        assertThat(Calendrier.jour(Instant.parse(instant))).isEqualTo(LocalDate.parse(jour));
    }

    @Test
    @DisplayName("CA-09.2 – T-09.6 : une date limite au 10 mars est passée à minuit, heure de Paris (D-37)")
    void passeeAMinuit() {
        Offre offre = new Offre(CONTENU, JOUR_MEME, informatique, novatek, StatutOffre.PUBLIEE);

        assertThat(offre.dateLimitePassee(Instant.parse("2027-03-10T22:59:59Z"))).isFalse();
        assertThat(offre.dateLimitePassee(Instant.parse("2027-03-10T23:00:00Z"))).isTrue();
        assertThat(Offre.creer(CONTENU, informatique, paul, LE_10_MARS).dateLimitePassee(LE_10_MARS)).isFalse();
    }

    private static <T> T avecId(T objet, Long id) {
        ReflectionTestUtils.setField(objet, "id", id);
        return objet;
    }
}
