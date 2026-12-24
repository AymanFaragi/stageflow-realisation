package fr.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.stageflow.JeuDeDonnees;
import java.time.Instant;
import java.time.LocalDate;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class OffreTest {

    private static final Instant CREATION = Instant.parse("2026-12-01T09:00:00Z");
    private static final Instant SOUMISSION = Instant.parse("2026-12-02T10:30:00Z");
    private static final Instant DECISION = Instant.parse("2026-12-03T14:00:00Z");
    /** Depuis C-01, un brouillon ne se soumet qu'avec une date limite (D-34). */
    private static final LocalDate DATE_LIMITE = LocalDate.of(2099, 12, 31);
    private static final ContenuOffre CONTENU =
            new ContenuOffre("Développeur Java", "Participer à un projet", 12, "Orléans", 2);
    private static final ContenuOffre AUTRE_CONTENU = new ContenuOffre("Autre", "Autre", 16, "Tours", 3);

    private final Filiere informatique = new Filiere("Informatique");
    private final Filiere gestion = new Filiere("Gestion");
    private final Entreprise novatek = new Entreprise("Novatek");
    private final Utilisateur paul = tuteur("paul.garnier", "Paul", "Garnier");
    private final Utilisateur nadia = tuteur("nadia.leroux", "Nadia", "Leroux");
    private final Utilisateur claire = new Utilisateur("claire.fontaine", "Claire", "Fontaine", "hache",
            Role.RESPONSABLE, informatique, null);

    @Test
    @DisplayName("CA-02.1 – T-02.1 : une offre créée est un brouillon de l'entreprise du tuteur")
    void creeUnBrouillon() {
        Offre offre = Offre.creer(CONTENU, informatique, paul, CREATION);

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.estModifiable()).isTrue();
        assertThat(offre.getEntreprise()).isSameAs(novatek);
        verifierContenu(offre, CONTENU, informatique);
        assertThat(offre.getHistorique()).singleElement()
                .satisfies(ligne -> verifierLigne(ligne, paul, CREATION, null, StatutOffre.BROUILLON));
    }

    @Test
    @DisplayName("CA-02.1 – T-02.1 : un brouillon se modifie sans changer de statut ni d'historique")
    void modifieUnBrouillon() {
        Offre offre = Offre.creer(CONTENU, informatique, paul, CREATION);

        offre.modifier(AUTRE_CONTENU, gestion);

        verifierContenu(offre, AUTRE_CONTENU, gestion);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getHistorique()).hasSize(1);
    }

    @Test
    @DisplayName("CA-02.2 – T-02.3 : la soumission change le statut et l'historise")
    void soumetUnBrouillon() {
        Offre offre = Offre.creer(CONTENU, DATE_LIMITE, informatique, paul, CREATION);

        offre.soumettre(nadia, SOUMISSION);

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        assertThat(offre.estModifiable()).isFalse();
        assertThat(offre.getHistorique()).hasSize(2);
        verifierLigne(offre.getHistorique().get(1), nadia, SOUMISSION, StatutOffre.BROUILLON, StatutOffre.SOUMISE);
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, mode = EnumSource.Mode.EXCLUDE, names = "BROUILLON")
    @DisplayName("CA-02.3 – T-02.4 : hors brouillon, une offre n'est ni modifiable ni soumise")
    void refuseHorsBrouillon(StatutOffre statut) {
        Offre offre = JeuDeDonnees.offre("Développeur Java", "Participer à un projet", "Orléans", statut,
                informatique, novatek);

        assertThatThrownBy(() -> offre.modifier(AUTRE_CONTENU, gestion))
                .isInstanceOf(RegleNonRespecteeException.class);
        assertThatThrownBy(() -> offre.soumettre(nadia, SOUMISSION))
                .isInstanceOf(RegleNonRespecteeException.class);

        assertThat(offre.getStatut()).isEqualTo(statut);
        verifierContenu(offre, CONTENU, informatique);
        assertThat(offre.getHistorique()).isEmpty();
    }

    @Test
    @DisplayName("CA-03.1 – T-03.1 : la publication change le statut et l'historise sans motif")
    void publieUneOffreSoumise() {
        Offre offre = soumise();

        offre.publier(claire, DECISION);

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(offre.attendUneDecision()).isFalse();
        assertThat(offre.getHistorique()).hasSize(3);
        verifierLigne(offre.getHistorique().get(2), claire, DECISION, StatutOffre.SOUMISE, StatutOffre.PUBLIEE);
        assertThat(offre.getHistorique().get(2).getMotif()).isNull();
        assertThat(offre.getMotifDernierRefus()).isNull();
    }

    @Test
    @DisplayName("CA-03.2 – T-03.2 : un refus rend l'offre modifiable et garde son motif dans l'historique")
    void refusePuisRecommence() {
        Offre offre = soumise();
        assertThat(offre.getMotifDernierRefus()).isNull();

        offre.refuser("Préciser les missions", claire, DECISION);

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        verifierLigne(offre.getHistorique().get(2), claire, DECISION, StatutOffre.SOUMISE, StatutOffre.BROUILLON);
        offre.modifier(AUTRE_CONTENU, informatique);
        assertThat(offre.getMotifDernierRefus()).isEqualTo("Préciser les missions");

        offre.soumettre(paul, DECISION);
        assertThat(offre.getMotifDernierRefus()).isNull();
        offre.refuser("Préciser le lieu", claire, DECISION);

        assertThat(offre.getMotifDernierRefus()).isEqualTo("Préciser le lieu");
        assertThat(offre.getHistorique()).extracting(ChangementOffre::getMotif)
                .containsExactly(null, null, "Préciser les missions", null, "Préciser le lieu");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 1000})
    @DisplayName("CA-03.3 – T-03.3 : un motif de 1 à 1 000 caractères est accepté")
    void accepteUnMotifAuxLimites(int longueur) {
        Offre offre = soumise();

        offre.refuser("m".repeat(longueur), claire, DECISION);

        assertThat(offre.getMotifDernierRefus()).hasSize(longueur);
    }

    @ParameterizedTest
    @NullSource
    @MethodSource("motifsInvalides")
    @DisplayName("CA-03.3 – T-03.3 : un motif absent, blanc ou trop long est refusé")
    void refuseUnMotifInvalide(String motif) {
        Offre offre = soumise();

        assertThatThrownBy(() -> offre.refuser(motif, claire, DECISION))
                .isInstanceOf(RegleNonRespecteeException.class);

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        assertThat(offre.getHistorique()).hasSize(2);
    }

    static Stream<String> motifsInvalides() {
        return Stream.of("", "  \n", "\u2003", "m".repeat(1001));
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, mode = EnumSource.Mode.EXCLUDE, names = "SOUMISE")
    @DisplayName("CA-03.3 – T-03.4 : seule une offre soumise est publiée ou refusée")
    void refuseUneDecisionHorsSoumission(StatutOffre statut) {
        Offre offre = JeuDeDonnees.offre("Développeur Java", "Participer à un projet", "Orléans", statut,
                informatique, novatek);

        assertThatThrownBy(() -> offre.publier(claire, DECISION)).isInstanceOf(RegleNonRespecteeException.class);
        assertThatThrownBy(() -> offre.refuser("Motif", claire, DECISION))
                .isInstanceOf(RegleNonRespecteeException.class);

        assertThat(offre.getStatut()).isEqualTo(statut);
        assertThat(offre.getHistorique()).isEmpty();
    }

    private Offre soumise() {
        Offre offre = Offre.creer(CONTENU, DATE_LIMITE, informatique, paul, CREATION);
        offre.soumettre(paul, SOUMISSION);
        return offre;
    }

    private static void verifierContenu(Offre offre, ContenuOffre contenu, Filiere filiere) {
        assertThat(new ContenuOffre(offre.getTitre(), offre.getDescription(), offre.getDureeSemaines(),
                offre.getLieu(), offre.getNombrePostes())).isEqualTo(contenu);
        assertThat(offre.getFiliere()).isSameAs(filiere);
    }

    private static void verifierLigne(ChangementOffre ligne, Utilisateur auteur, Instant date, StatutOffre ancien,
            StatutOffre nouveau) {
        assertThat(ligne.getAuteur()).isSameAs(auteur);
        assertThat(ligne.getDateHeure()).isEqualTo(date);
        assertThat(ligne.getAncienStatut()).isEqualTo(ancien);
        assertThat(ligne.getNouveauStatut()).isEqualTo(nouveau);
    }

    private Utilisateur tuteur(String identifiant, String prenom, String nom) {
        return new Utilisateur(identifiant, prenom, nom, "hache", Role.TUTEUR, null, novatek);
    }
}
