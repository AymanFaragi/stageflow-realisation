package fr.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.stageflow.JeuDeDonnees;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class OffreTest {

    private static final Instant CREATION = Instant.parse("2026-12-01T09:00:00Z");
    private static final Instant SOUMISSION = Instant.parse("2026-12-02T10:30:00Z");
    private static final ContenuOffre CONTENU =
            new ContenuOffre("Développeur Java", "Participer à un projet", 12, "Orléans", 2);
    private static final ContenuOffre AUTRE_CONTENU = new ContenuOffre("Autre", "Autre", 16, "Tours", 3);

    private final Filiere informatique = new Filiere("Informatique");
    private final Filiere gestion = new Filiere("Gestion");
    private final Entreprise novatek = new Entreprise("Novatek");
    private final Utilisateur paul = tuteur("paul.garnier", "Paul", "Garnier");
    private final Utilisateur nadia = tuteur("nadia.leroux", "Nadia", "Leroux");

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
        Offre offre = Offre.creer(CONTENU, informatique, paul, CREATION);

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
