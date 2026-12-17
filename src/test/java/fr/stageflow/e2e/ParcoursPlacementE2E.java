package fr.stageflow.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Parcours P2, étapes 1 à 5, sans souris. Chaque classe démarre avec une base neuve : P1 est d'abord rejoué. */
class ParcoursPlacementE2E extends SocleParcours {

    private static final String TESTEUR = "Testeur logiciel";

    @Test
    @DisplayName("CA-06.1, CA-06.2, CA-08.1 – T-06.16, T-08.8 : P2, de la candidature au placement, au clavier")
    void placeLina() {
        paulCreeEtSoumet();
        claireRefuse();
        paulLitLeMotifEtCorrige();
        clairePublie();
        claireLitLeTableauDeBord("1", "25,0 %");
        linaTrouveLOffre();

        linaCandidateAuxDeuxOffres();
        paulRetientLina();
        linaAccepte();
        lOffreEstPourvue();
        claireVoitLePlacement();
    }

    /** Étape 1 : Lina est sur la page de « Développeur Java », trouvée à la fin de P1. */
    private void linaCandidateAuxDeuxOffres() {
        candidater();
        activer(lien("Retour à mes candidatures"));
        activer(lien("Voir les offres de stage"));
        remplir("Mot-clé", "testeur");
        activer(bouton("Rechercher"));
        activer(lien(TESTEUR));
        candidater();
        seDeconnecter();
    }

    /** Étape 2. */
    private void paulRetientLina() {
        connecter("paul.garnier");
        activer(lien("Offres de mon entreprise"));
        activer(lien(TITRE));
        activer(lien("Lina Morel"));
        activer(bouton("Mettre en étude"));
        verifierLaConfirmation("étude");
        activer(bouton("Retenir"));
        verifierLaConfirmation("retenue");
        seDeconnecter();
    }

    /** Étape 3. */
    private void linaAccepte() {
        connecter("lina.morel");
        activer(lien("Mes candidatures"));
        activer(lien(TITRE));
        activer(bouton("Accepter ce stage"));
        verifierLaConfirmation("Stage accepté");
    }

    /** Étape 4 : la candidature à « Testeur logiciel » est retirée, et l'offre pourvue. */
    private void lOffreEstPourvue() {
        assertThat(ligne(TITRE)).containsText("Acceptée");
        assertThat(ligne(TESTEUR)).containsText("Retirée");
        seDeconnecter();
        connecter("paul.garnier");
        activer(lien("Offres de mon entreprise"));
        assertThat(ligne(TITRE)).containsText("Pourvue");
        activer(lien(TITRE));
        assertThat(page.getByText("1 sur 1")).isVisible();
    }

    /** Étape 5 : une offre pourvue de plus, et le taux de placement passe de 1 sur 4 à 2 sur 4. */
    private void claireVoitLePlacement() {
        seDeconnecter();
        claireLitLeTableauDeBord("2", "50,0 %");
    }

    private void claireLitLeTableauDeBord(String pourvues, String taux) {
        connecter("claire.fontaine");
        activer(lien("Tableau de bord de ma filière"));
        assertThat(valeur("Offres pourvues")).hasText(pourvues);
        assertThat(valeur("Taux de placement")).containsText(taux);
        seDeconnecter();
    }

    private Locator valeur(String libelle) {
        return page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHas(
                page.getByRole(AriaRole.ROWHEADER, new Page.GetByRoleOptions().setName(libelle).setExact(true))))
                .locator("td");
    }

    private void candidater() {
        remplir("Lettre de motivation (obligatoire, 5 000 caractères au plus)", "Votre projet m'intéresse.");
        activer(bouton("Envoyer ma candidature"));
        verifierLaConfirmation("Candidature envoyée");
    }

    private Locator ligne(String titre) {
        return page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHas(
                page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(titre).setExact(true))));
    }
}
