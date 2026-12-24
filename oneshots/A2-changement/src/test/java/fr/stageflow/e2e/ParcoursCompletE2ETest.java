package fr.stageflow.e2e;

import fr.stageflow.DonneesTest;
import org.htmlunit.WebClient;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlAnchor;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSelect;
import org.htmlunit.html.HtmlTextArea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de bout en bout : l'application démarre sur un port réel avec ses données de démonstration,
 * et un navigateur sans interface (HtmlUnit) joue les parcours des trois rôles via l'interface web.
 */
@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:stageflow-e2e;DB_CLOSE_DELAY=-1")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ParcoursCompletE2ETest {

    private static final String TITRE = "Stage E2E assurance qualité";

    @LocalServerPort
    private int port;

    private WebClient navigateur;

    @BeforeEach
    void ouvrirNavigateur() {
        navigateur = new WebClient();
        navigateur.getOptions().setJavaScriptEnabled(false);
        navigateur.getOptions().setCssEnabled(false);
        navigateur.getOptions().setThrowExceptionOnFailingStatusCode(false);
    }

    @AfterEach
    void fermerNavigateur() {
        navigateur.close();
    }

    private String url(String chemin) {
        return "http://localhost:" + port + chemin;
    }

    private HtmlPage connexion(String identifiant) throws IOException {
        HtmlPage page = navigateur.getPage(url("/connexion"));
        HtmlForm form = page.getForms().get(page.getForms().size() - 1);
        form.getInputByName("identifiant").setValue(identifiant);
        form.getInputByName("motDePasse").setValue(DonneesTest.MOT_DE_PASSE_DEMO);
        return bouton(page, "Se connecter").click();
    }

    private HtmlPage deconnexion(HtmlPage page) throws IOException {
        return bouton(page, "Se déconnecter").click();
    }

    private static HtmlElement bouton(HtmlPage page, String texte) {
        return page.getByXPath("//button").stream()
                .map(HtmlElement.class::cast)
                .filter(b -> b.getTextContent().strip().equals(texte))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Bouton introuvable : " + texte));
    }

    private static HtmlPage lien(HtmlPage page, String texte) throws IOException {
        return page.getAnchorByText(texte).click();
    }

    private static String texte(HtmlPage page) {
        return page.asNormalizedText();
    }

    @Test
    @Order(1)
    void parcoursCompletDeLaPublicationALAttributionDuStage() throws IOException {
        // 1. Le tuteur crée une offre (brouillon) puis la soumet
        HtmlPage page = connexion("tuteur.nebula");
        assertThat(page.getTitleText()).contains("Offres de mon entreprise");
        page = lien(page, "Créer une offre");
        HtmlForm form = page.getForms().get(page.getForms().size() - 1);
        form.getInputByName("titre").setValue(TITRE);
        form.<HtmlTextArea>getOneHtmlElementByAttribute("textarea", "name", "description")
                .setText("Écriture de tests automatisés de bout en bout.");
        HtmlSelect filiere = form.getSelectByName("filiereId");
        filiere.setSelectedAttribute(filiere.getOptionByText("Informatique"), true);
        form.getInputByName("dureeSemaines").setValue("10");
        form.getInputByName("lieu").setValue("Toulouse");
        form.getInputByName("nombrePostes").setValue("1");
        LocalDate dateLimite = LocalDate.now().plusDays(15);
        form.getInputByName("dateLimite").setValue(dateLimite.toString());
        page = bouton(page, "Enregistrer").click();
        assertThat(texte(page)).contains("Offre créée en brouillon.", "Brouillon");
        page = bouton(page, "Soumettre au responsable").click();
        assertThat(texte(page)).contains("Offre soumise au responsable de filière.");
        String urlOffreTuteur = page.getUrl().toString();
        deconnexion(page);

        // 2. Le responsable refuse avec un motif : l'offre revient en brouillon
        page = connexion("resp.info");
        page = lien(page, "Offres de la filière");
        page = lien(page, TITRE);
        page.<HtmlTextArea>getHtmlElementById("motif").setText("Préciser les outils utilisés.");
        page = bouton(page, "Refuser l'offre").click();
        assertThat(texte(page)).contains("Offre refusée : elle revient en brouillon.");
        deconnexion(page);

        // 3. Le tuteur voit le motif, resoumet ; le responsable publie
        page = connexion("tuteur.nebula");
        page = navigateur.getPage(urlOffreTuteur);
        assertThat(texte(page)).contains("Préciser les outils utilisés.");
        page = bouton(page, "Soumettre au responsable").click();
        deconnexion(page);
        page = connexion("resp.info");
        page = lien(page, "Offres de la filière");
        page = lien(page, TITRE);
        page = bouton(page, "Publier l'offre").click();
        assertThat(texte(page)).contains("Offre publiée.");
        deconnexion(page);

        // 4. L'étudiant recherche l'offre par mot-clé et lieu, puis candidate
        page = connexion("etu.dylan");
        HtmlForm recherche = page.getForms().stream()
                .filter(f -> "get".equalsIgnoreCase(f.getMethodAttribute())).findFirst().orElseThrow();
        recherche.getInputByName("motCle").setValue("assurance");
        recherche.getInputByName("lieu").setValue("toulouse");
        page = bouton(page, "Rechercher").click();
        String limite = dateLimite.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        assertThat(texte(page)).contains("1 offre(s) publiée(s) trouvée(s).", TITRE, "Candidature jusqu'au " + limite);
        page = lien(page, TITRE);
        assertThat(texte(page)).contains("Vous pouvez candidater jusqu'au " + limite + " inclus.");
        page.<HtmlTextArea>getHtmlElementById("lettreMotivation").setText("Les tests automatisés me passionnent.");
        page = bouton(page, "Envoyer ma candidature").click();
        assertThat(texte(page)).contains("Candidature envoyée.", "Soumise");
        deconnexion(page);

        // 5. Le tuteur étudie puis retient la candidature
        page = connexion("tuteur.nebula");
        page = navigateur.getPage(urlOffreTuteur);
        page = lien(page, "Dylan Moreau");
        page = bouton(page, "Passer en étude").click();
        assertThat(texte(page)).contains("Candidature passée « en étude ».");
        page = bouton(page, "Retenir").click();
        assertThat(texte(page)).contains("Candidature retenue.");
        deconnexion(page);

        // 6. L'étudiant accepte : l'offre (1 poste) devient pourvue
        page = connexion("etu.dylan");
        page = lien(page, "Mes candidatures");
        page = lien(page, TITRE);
        page = bouton(page, "Accepter ce stage").click();
        assertThat(texte(page)).contains("Stage accepté");
        assertThat(page.getHtmlElementById("statut-candidature").getTextContent()).isEqualTo("Acceptée");
        assertThat(texte(page)).contains("Retenue", "Acceptée"); // historique
        deconnexion(page);

        // 7. Le tableau de bord du responsable reflète le placement (Chloé + Dylan sur 4 étudiants)
        page = connexion("resp.info");
        assertThat(page.getTitleText()).contains("Tableau de bord");
        assertThat(page.getHtmlElementById("taux-placement").getTextContent()).isEqualTo("50,0 %");
        assertThat(page.getHtmlElementById("offres-pourvue").getTextContent()).isEqualTo("2");
        page = lien(page, "Offres de la filière");
        page = lien(page, TITRE);
        assertThat(texte(page)).contains("Pourvue", "1 attribué(s) sur 1");
    }

    @Test
    @Order(2)
    void uneOffreDontLaDateLimiteEstPasseeNApparaitPlusPourLEtudiant() throws IOException {
        HtmlPage page = connexion("etu.alice");
        assertThat(texte(page)).doesNotContain("Intégrateur web accessible");
        page = lien(page, "Mes candidatures");
        page = lien(page, "Intégrateur web accessible");
        assertThat(texte(page)).contains("(dépassée)", "Soumise");
        deconnexion(page);

        page = connexion("tuteur.nebula");
        assertThat(texte(page)).contains("Intégrateur web accessible", "(dépassée)");
    }

    @Test
    @Order(3)
    void lesAccesNonAutorisesSontRefuses() throws IOException {
        HtmlPage page = navigateur.getPage(url("/etudiant/candidatures"));
        assertThat(page.getUrl().getPath()).isEqualTo("/connexion");

        page = connexion("etu.alice");
        page = navigateur.getPage(url("/tuteur/offres"));
        assertThat(page.getWebResponse().getStatusCode()).isEqualTo(403);
        assertThat(texte(page)).contains("Accès refusé");
        page = navigateur.getPage(url("/responsable/tableau-de-bord"));
        assertThat(page.getWebResponse().getStatusCode()).isEqualTo(403);
    }

    @Test
    @Order(4)
    void mauvaisMotDePasse() throws IOException {
        HtmlPage page = navigateur.getPage(url("/connexion"));
        HtmlForm form = page.getForms().get(page.getForms().size() - 1);
        form.getInputByName("identifiant").setValue("etu.alice");
        form.getInputByName("motDePasse").setValue("mauvais");
        page = bouton(page, "Se connecter").click();
        assertThat(texte(page)).contains("Identifiant ou mot de passe incorrect.");
    }

    @Test
    @Order(5)
    void utilisableAuClavier() throws IOException {
        HtmlPage page = navigateur.getPage(url("/connexion"));
        assertThat(page.getDocumentElement().getAttribute("lang")).isEqualTo("fr");

        // Le premier élément atteint par Tab est le lien d'évitement vers le contenu
        DomElement premier = page.tabToNextElement();
        assertThat(premier).isInstanceOf(HtmlAnchor.class);
        assertThat(premier.getTextContent()).isEqualTo("Aller au contenu principal");

        // Saisie et validation du formulaire uniquement au clavier (Tab puis Entrée)
        HtmlInput identifiant = page.getHtmlElementById("identifiant");
        identifiant.focus();
        identifiant.type("etu.alice");
        DomElement suivant = page.tabToNextElement();
        assertThat(suivant.getId()).isEqualTo("motDePasse");
        ((HtmlInput) suivant).type(DonneesTest.MOT_DE_PASSE_DEMO);
        HtmlPage apres = (HtmlPage) ((HtmlInput) suivant).type('\n');
        assertThat(apres.getTitleText()).contains("Offres de stage");

        // Tous les champs de saisie de l'application ont une étiquette associée
        for (String chemin : List.of("/etudiant/offres", "/etudiant/offres/"
                + idPremiereOffre(apres))) {
            HtmlPage p = navigateur.getPage(url(chemin));
            for (DomElement champ : p.getByXPath("//input[not(@type='hidden')]|//textarea|//select")
                    .stream().map(DomElement.class::cast).toList()) {
                assertThat(p.getByXPath("//label[@for='" + champ.getId() + "']"))
                        .as("étiquette du champ %s sur %s", champ.getId(), chemin).isNotEmpty();
            }
        }
    }

    private static String idPremiereOffre(HtmlPage listeOffres) {
        HtmlAnchor lien = listeOffres.getByXPath("//li[@class='carte']//a").stream()
                .map(HtmlAnchor.class::cast).findFirst().orElseThrow();
        String href = lien.getHrefAttribute();
        return href.substring(href.lastIndexOf('/') + 1);
    }
}
