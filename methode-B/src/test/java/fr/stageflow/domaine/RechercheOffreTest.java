package fr.stageflow.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import fr.stageflow.JeuDeDonnees;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RechercheOffreTest {

    private static final String JAVA = "Développeur Java";
    private static final String WEB = "Développeur web";
    private static final String TESTEUR = "Testeur logiciel";

    private final List<Offre> offres = List.of(
            offre(JAVA, "Participer à un projet", "Orléans"),
            offre(WEB, "Créer des pages", "Tours"),
            offre(TESTEUR, "Écrire des scénarios de recette", "Orléans"));

    @Test
    @DisplayName("CA-01.2 – T-01.1 : mot-clé et lieu se cumulent, sans casse ni accents")
    void cumuleMotCleEtLieu() {
        assertThat(trouver("DEVELOPPEUR", "orle")).containsExactly(JAVA);
    }

    @ParameterizedTest
    @ValueSource(strings = {"scenarios", "SCÉNARIOS", "de recette"})
    @DisplayName("CA-01.2 – T-01.2 : un texte présent seulement dans la description suffit")
    void chercheDansLaDescription(String motCle) {
        assertThat(trouver(motCle, null)).containsExactly(TESTEUR);
    }

    @ParameterizedTest
    @CsvSource(value = {"null,null", "'',''", "'   ','  '"}, nullValues = "null")
    @DisplayName("CA-01.2 – T-01.3 : un critère vide ou absent ne filtre pas")
    void ignoreLesCriteresVides(String motCle, String lieu) {
        assertThat(trouver(motCle, lieu)).containsExactly(JAVA, WEB, TESTEUR);
    }

    @Test
    @DisplayName("CA-01.2 – T-01.3 : les espaces autour du texte sont ignorés")
    void ignoreLesEspacesAutour() {
        assertThat(trouver("  java ", " Orléans  ")).containsExactly(JAVA);
    }

    @Test
    @DisplayName("CA-01.2 – T-01.3 : un seul critère suffit")
    void accepteUnSeulCritere() {
        assertThat(trouver("développeur", "")).containsExactly(JAVA, WEB);
        assertThat(trouver("", "ORLEANS")).containsExactly(JAVA, TESTEUR);
    }

    @Test
    @DisplayName("CA-01.2 – T-01.3 : rien ne correspond, et lieu et titre ne sont pas confondus")
    void neTrouveRien() {
        assertThat(trouver("boulanger", null)).isEmpty();
        assertThat(trouver(null, "Java")).isEmpty();
        assertThat(trouver("Tours", null)).isEmpty();
    }

    private List<String> trouver(String motCle, String lieu) {
        RechercheOffre recherche = new RechercheOffre(motCle, lieu);
        return offres.stream().filter(recherche::correspond).map(Offre::getTitre).toList();
    }

    private static Offre offre(String titre, String description, String lieu) {
        return JeuDeDonnees.offre(titre, description, lieu, StatutOffre.PUBLIEE, new Filiere("Informatique"),
                new Entreprise("Novatek"));
    }
}
