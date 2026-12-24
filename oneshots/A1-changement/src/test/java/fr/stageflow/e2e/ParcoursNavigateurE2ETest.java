package fr.stageflow.e2e;

import org.htmlunit.FailingHttpStatusCodeException;
import org.htmlunit.WebClient;
import org.htmlunit.html.DomElement;
import org.htmlunit.html.HtmlAnchor;
import org.htmlunit.html.HtmlButton;
import org.htmlunit.html.HtmlElement;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSelect;
import org.htmlunit.html.HtmlTextArea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests de bout en bout : l'application complète démarre sur un port HTTP réel avec ses données
 * de démonstration, et un navigateur sans interface (HtmlUnit) joue les parcours des trois rôles.
 */
@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:stageflow-e2e;DB_CLOSE_DELAY=-1")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ParcoursNavigateurE2ETest {

    private static final String DEMO = "Stage2026!";

    @LocalServerPort
    private int port;

    private final List<WebClient> navigateurs = new ArrayList<>();

    @AfterEach
    void fermer() {
        navigateurs.forEach(WebClient::close);
    }

    private WebClient navigateur() {
        WebClient client = new WebClient();
        client.getOptions().setCssEnabled(false);
        client.getOptions().setJavaScriptEnabled(false);
        navigateurs.add(client);
        return client;
    }

    private String url(String chemin) {
        return "http://localhost:" + port + chemin;
    }

    private HtmlPage connecter(String identifiant) throws IOException {
        HtmlPage connexion = navigateur().getPage(url("/connexion"));
        HtmlForm form = connexion.getForms().get(connexion.getForms().size() - 1);
        form.<HtmlInput>getInputByName("identifiant").type(identifiant);
        form.<HtmlInput>getInputByName("motDePasse").type(DEMO);
        return bouton(connexion, "Se connecter").click();
    }

    private static HtmlButton bouton(HtmlPage page, String libelle) {
        return page.getByXPath("//button").stream()
                .map(HtmlButton.class::cast)
                .filter(b -> b.asNormalizedText().equals(libelle))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Bouton introuvable : " + libelle + "\n" + page.asNormalizedText()));
    }

    private static HtmlPage lien(HtmlPage page, String texte) throws IOException {
        HtmlAnchor a = page.getAnchorByText(texte);
        return a.click();
    }

    private static String texte(HtmlPage page) {
        return page.asNormalizedText();
    }

    @Test
    void parcoursCompletDeLaPublicationALAttributionDuPoste() throws IOException {
        // 1. Le tuteur crée une offre (brouillon) puis la soumet
        HtmlPage tuteur = connecter("julien.mercier");
        assertThat(tuteur.getUrl().getPath()).isEqualTo("/tuteur/offres");
        HtmlPage formulaire = lien(tuteur, "Créer une offre");
        ((HtmlInput) formulaire.getElementById("titre")).type("Développeur Kotlin embarqué");
        ((HtmlTextArea) formulaire.getElementById("description")).type("Applications mobiles pour capteurs.");
        HtmlSelect filiere = (HtmlSelect) formulaire.getElementById("filiereId");
        filiere.setSelectedAttribute(filiere.getOptionByText("Informatique"), true);
        HtmlInput duree = (HtmlInput) formulaire.getElementById("dureeSemaines");
        duree.setValue("14");
        ((HtmlInput) formulaire.getElementById("lieu")).type("Annecy");
        ((HtmlInput) formulaire.getElementById("dateLimite"))
                .setValue(java.time.LocalDate.now().plusDays(30).toString());
        HtmlPage offre = bouton(formulaire, "Enregistrer le brouillon").click();
        assertThat(texte(offre)).contains("Offre créée en brouillon.").contains("Brouillon");
        offre = bouton(offre, "Soumettre au responsable").click();
        assertThat(texte(offre)).contains("Offre soumise au responsable de filière.");
        String cheminOffreTuteur = offre.getUrl().getPath();

        // 2. La responsable de la filière la publie
        HtmlPage responsable = connecter("helene.rousseau");
        assertThat(texte(responsable)).contains("Tableau de bord");
        HtmlPage liste = navigateurs.get(1).getPage(url("/responsable/offres?statut=SOUMISE"));
        HtmlPage aValider = lien(liste, "Développeur Kotlin embarqué");
        HtmlPage publiee = bouton(aValider, "Publier l'offre").click();
        assertThat(texte(publiee)).contains("Offre publiée");

        // 3. L'étudiante la trouve par mot-clé et lieu, puis candidate
        HtmlPage etudiante = connecter("chloe.bernard");
        HtmlForm recherche = ((HtmlInput) etudiante.getElementById("motCle")).getEnclosingForm();
        recherche.<HtmlInput>getInputByName("motCle").type("kotlin");
        recherche.<HtmlInput>getInputByName("lieu").type("annecy");
        HtmlPage resultats = bouton(etudiante, "Rechercher").click();
        assertThat(texte(resultats)).contains("1 offre(s) trouvée(s)");
        HtmlPage detail = lien(resultats, "Développeur Kotlin embarqué");
        ((HtmlTextArea) detail.getElementById("lettreMotivation")).type("Passionnée par l'embarqué.");
        HtmlPage candidature = bouton(detail, "Envoyer ma candidature").click();
        assertThat(texte(candidature)).contains("Votre candidature a été envoyée.").contains("Soumise");

        // 4. Le tuteur l'étudie puis la retient
        HtmlPage offreTuteur = navigateurs.get(0).getPage(url(cheminOffreTuteur));
        HtmlPage candTuteur = lien(offreTuteur, "Chloé Bernard");
        candTuteur = bouton(candTuteur, "Passer en étude").click();
        assertThat(texte(candTuteur)).contains("En étude");
        candTuteur = bouton(candTuteur, "Retenir").click();
        assertThat(texte(candTuteur)).contains("Candidature passée au statut « Retenue ».");

        // 5. L'étudiante accepte : ses autres candidatures actives sont retirées
        HtmlPage maCandidature = navigateurs.get(2).getPage(candidature.getUrl());
        HtmlPage acceptee = bouton(maCandidature, "Accepter ce stage").click();
        assertThat(texte(acceptee)).contains("stage accepté").contains("Acceptée");
        HtmlPage mesCandidatures = lien(acceptee, "Mes candidatures");
        assertThat(texte(mesCandidatures)).contains("Retirée").doesNotContain("Retenue");

        // 6. L'offre (1 poste) est pourvue et l'historique est visible
        HtmlPage offreFinale = navigateurs.get(0).getPage(url(cheminOffreTuteur));
        assertThat(texte(offreFinale)).contains("Pourvue").contains("Historique des statuts")
                .contains("Hélène Rousseau").contains("Chloé Bernard");

        // 7. Le tableau de bord de la filière reflète le placement (1 étudiant sur 4)
        HtmlPage tableau = navigateurs.get(1).getPage(url("/responsable/tableau-de-bord"));
        assertThat(tableau.getElementById("taux-placement").asNormalizedText()).isEqualTo("25,0 %");
        assertThat(tableau.getElementById("offres-POURVUE").asNormalizedText()).isEqualTo("1");
    }

    @Test
    void refusDAccesAffichePageEnFrancais() throws IOException {
        HtmlPage etudiant = connecter("alice.martin");
        WebClient client = navigateurs.get(0);
        assertThat(etudiant.getUrl().getPath()).isEqualTo("/etudiant/offres");
        assertThatThrownBy(() -> client.getPage(url("/tuteur/offres")))
                .isInstanceOf(FailingHttpStatusCodeException.class)
                .satisfies(e -> {
                    FailingHttpStatusCodeException ex = (FailingHttpStatusCodeException) e;
                    assertThat(ex.getStatusCode()).isEqualTo(403);
                    assertThat(ex.getResponse().getContentAsString()).contains("Accès refusé");
                });
    }

    @Test
    void connexionEtNavigationAuClavier() throws IOException {
        HtmlPage page = navigateur().getPage(url("/connexion"));
        assertThat(page.getDocumentElement().getAttribute("lang")).isEqualTo("fr");

        // Le premier arrêt de tabulation est le lien d'évitement vers le contenu
        HtmlElement premier = page.tabToNextElement();
        assertThat(premier.asNormalizedText()).isEqualTo("Aller au contenu principal");
        assertThat(premier.getAttribute("href")).isEqualTo("#contenu");

        // Saisie au clavier, validation par la touche Entrée
        HtmlElement champ = page.tabToNextElement();
        while (!"identifiant".equals(champ.getId())) {
            champ = page.tabToNextElement();
        }
        champ.type("emma.moreau");
        HtmlElement motDePasse = page.tabToNextElement();
        assertThat(motDePasse.getId()).isEqualTo("motDePasse");
        motDePasse.type(DEMO);
        HtmlPage accueil = (HtmlPage) motDePasse.type('\n');
        assertThat(accueil.getUrl().getPath()).isEqualTo("/etudiant/offres");
    }

    @Test
    void chaqueChampDeFormulaireAUneEtiquette() throws IOException {
        List<HtmlPage> pages = new ArrayList<>();
        pages.add(navigateur().getPage(url("/connexion")));
        HtmlPage tuteur = connecter("sophie.garnier");
        pages.add(lien(tuteur, "Créer une offre"));
        HtmlPage etudiant = connecter("alice.martin");
        pages.add(etudiant);
        pages.add(lien(etudiant, "Développeur Java / Spring Boot"));
        HtmlPage responsable = connecter("marc.fontaine");
        pages.add(lien(responsable, "Offres de la filière"));

        for (HtmlPage page : pages) {
            assertThat(page.getElementById("contenu")).as("zone principale de %s", page.getUrl()).isNotNull();
            for (DomElement controle : page.getElementsByTagName("*")) {
                boolean saisie = controle instanceof HtmlTextArea || controle instanceof HtmlSelect
                        || (controle instanceof HtmlInput input && !"hidden".equals(input.getTypeAttribute()));
                if (saisie) {
                    String id = controle.getId();
                    assertThat(id).as("champ sans id sur %s", page.getUrl()).isNotEmpty();
                    assertThat(page.getByXPath("//label[@for='" + id + "']"))
                            .as("étiquette du champ %s sur %s", id, page.getUrl()).isNotEmpty();
                }
            }
        }
    }
}
