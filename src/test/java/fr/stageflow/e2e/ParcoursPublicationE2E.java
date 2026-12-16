package fr.stageflow.e2e;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Parcours P1, sans souris : chaque champ, lien et bouton est atteint avec la touche Tab. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ParcoursPublicationE2E {

    private static final String MOT_DE_PASSE = UUID.randomUUID().toString();
    private static final String TITRE = "Développeur Java";
    private static final String MOTIF = "Préciser les missions";
    private static final int TABULATIONS_MAX = 60;

    @LocalServerPort
    private int port;

    private Playwright playwright;
    private Page page;

    @DynamicPropertySource
    static void fixerLeMotDePasse(DynamicPropertyRegistry proprietes) {
        proprietes.add("STAGEFLOW_DEMO_PASSWORD", () -> MOT_DE_PASSE);
    }

    @BeforeEach
    void ouvrirEdge() {
        // L'Edge installé suffit : aucun navigateur n'est téléchargé.
        playwright = Playwright.create(new Playwright.CreateOptions()
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
        Browser edge = playwright.chromium().launch(new BrowserType.LaunchOptions().setChannel("msedge"));
        page = edge.newPage(new Browser.NewPageOptions().setBaseURL("http://localhost:" + port));
    }

    @AfterEach
    void fermerEdge() {
        playwright.close();
    }

    @Test
    @DisplayName("CA-03.1, CA-03.2 – T-03.18 : P1, de la création de l'offre à sa publication, au clavier")
    void publieApresUnRefus() {
        paulCreeEtSoumet();
        claireRefuse();
        paulLitLeMotifEtCorrige();
        clairePublie();
        linaTrouveLOffre();
    }

    private void paulCreeEtSoumet() {
        connecter("paul.garnier");
        activer(lien("Offres de mon entreprise"));
        activer(lien("Créer une offre"));
        remplir("Titre", TITRE);
        remplir("Description", "Participer à un projet");
        choisir("Filière ciblée", "Informatique");
        remplir("Durée en semaines", "12");
        remplir("Lieu", "Orléans");
        remplir("Nombre de postes", "1");
        activer(bouton("Enregistrer le brouillon"));
        activer(bouton("Soumettre au responsable"));
        verifierLaConfirmation("Offre soumise");
        seDeconnecter();
    }

    private void claireRefuse() {
        connecter("claire.fontaine");
        activer(lien("Offres de ma filière"));
        activer(lien(TITRE));
        remplir("Motif du refus", MOTIF);
        activer(bouton("Refuser l’offre"));
        verifierLaConfirmation("Offre refusée");
        assertThat(lien(TITRE)).hasCount(0);
        seDeconnecter();
    }

    private void paulLitLeMotifEtCorrige() {
        connecter("paul.garnier");
        activer(lien("Offres de mon entreprise"));
        activer(lien(TITRE));
        assertThat(page.getByText(MOTIF).first()).isVisible();
        activer(lien("Modifier"));
        remplir("Description", "Développer et tester les services d'une application");
        activer(bouton("Enregistrer le brouillon"));
        activer(bouton("Soumettre au responsable"));
        verifierLaConfirmation("Offre soumise");
        seDeconnecter();
    }

    private void clairePublie() {
        connecter("claire.fontaine");
        activer(lien("Offres de ma filière"));
        activer(lien(TITRE));
        activer(bouton("Publier l’offre"));
        verifierLaConfirmation("Offre publiée");
        seDeconnecter();
    }

    private void linaTrouveLOffre() {
        connecter("lina.morel");
        remplir("Mot-clé", "java");
        remplir("Lieu", "Orléans");
        activer(bouton("Rechercher"));
        assertThat(page.locator("tbody tr")).hasCount(1);
        activer(lien(TITRE));
        assertThat(page.getByText("Développer et tester les services d'une application")).isVisible();
    }

    private void connecter(String identifiant) {
        page.navigate("/connexion");
        remplir("Identifiant", identifiant);
        remplir("Mot de passe", MOT_DE_PASSE);
        activer(bouton("Se connecter"));
    }

    private void seDeconnecter() {
        activer(bouton("Se déconnecter"));
        verifierLaConfirmation("déconnecté");
    }

    private void verifierLaConfirmation(String texte) {
        assertThat(page.getByRole(AriaRole.STATUS)).containsText(texte);
    }

    private Locator lien(String nom) {
        return page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(nom));
    }

    private Locator bouton(String nom) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(nom));
    }

    /** Remplace le texte du champ. */
    private void remplir(String libelle, String texte) {
        Locator champ = page.getByLabel(libelle);
        atteindre(champ);
        page.keyboard().press("Control+A");
        page.keyboard().type(texte);
        assertThat(champ).hasValue(texte);
    }

    private void choisir(String libelle, String option) {
        Locator liste = page.getByLabel(libelle);
        atteindre(liste);
        page.keyboard().type(option);
        assertThat(liste.locator("option:checked")).hasText(option);
    }

    private void activer(Locator element) {
        atteindre(element);
        page.keyboard().press("Enter");
    }

    private void atteindre(Locator element) {
        element.waitFor();
        for (int i = 0; i < TABULATIONS_MAX; i++) {
            if (Boolean.TRUE.equals(element.evaluate("e => e === document.activeElement"))) {
                return;
            }
            page.keyboard().press("Tab");
        }
        throw new AssertionError("Élément inaccessible au clavier : " + element);
    }
}
