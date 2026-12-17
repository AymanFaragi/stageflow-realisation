package fr.stageflow.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Parcours P2, étapes 1 à 4, sans souris. Chaque classe démarre avec une base neuve : P1 est d'abord rejoué. */
class ParcoursPlacementE2E extends SocleParcours {

    private static final String TESTEUR = "Testeur logiciel";

    @Test
    @DisplayName("CA-06.1, CA-06.2 – T-06.16 : P2, de la candidature au placement, au clavier")
    void placeLina() {
        paulCreeEtSoumet();
        claireRefuse();
        paulLitLeMotifEtCorrige();
        clairePublie();
        linaTrouveLOffre();

        linaCandidateAuxDeuxOffres();
        paulRetientLina();
        linaAccepte();
        lOffreEstPourvue();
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
