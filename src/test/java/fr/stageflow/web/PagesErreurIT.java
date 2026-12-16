package fr.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;

import fr.stageflow.JeuDeDonnees;
import fr.stageflow.domaine.StatutOffre;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/** Pages d'erreur réellement reçues par un navigateur : MockMvc ne les affiche pas. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "stageflow.demonstration.active=false")
@Import(JeuDeDonnees.class)
class PagesErreurIT {

    private static final Pattern JETON = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    @LocalServerPort
    private int port;

    @Autowired
    private JeuDeDonnees donnees;

    private final HttpClient navigateur = HttpClient.newBuilder().cookieHandler(new CookieManager())
            .followRedirects(HttpClient.Redirect.NORMAL).build();

    @BeforeEach
    void connecterLina() throws Exception {
        donnees.reinitialiser();
        Matcher jeton = JETON.matcher(lire("/connexion").body());
        assertThat(jeton.find()).isTrue();
        String formulaire = "identifiant=lina.morel&motDePasse=" + JeuDeDonnees.MOT_DE_PASSE + "&_csrf="
                + URLEncoder.encode(jeton.group(1), StandardCharsets.UTF_8);
        HttpResponse<String> accueil = navigateur.send(HttpRequest.newBuilder(adresse("/connexion"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formulaire)).build(),
                HttpResponse.BodyHandlers.ofString());
        assertThat(accueil.uri().getPath()).isEqualTo("/offres");
    }

    @Test
    @DisplayName("CA-01.3 – T-01.10 : la page 403 est en français et ne révèle rien de l'offre")
    void page403() throws Exception {
        Long id = donnees.offreInformatique("Architecte cloud", "Plans", "Orléans", StatutOffre.BROUILLON);

        HttpResponse<String> reponse = lire("/offres/" + id);

        verifier(reponse, 403, "Accès refusé");
        assertThat(reponse.body()).doesNotContainIgnoringCase("Architecte", "Plans", "Brouillon");
    }

    @Test
    @DisplayName("CA-01.3 – T-01.11 : offre ou page inexistante, page 404 en français")
    void page404() throws Exception {
        verifier(lire("/offres/999999"), 404, "Page introuvable");
        verifier(lire("/adresse-inconnue"), 404, "Page introuvable");
    }

    @Test
    @DisplayName("CA-01.3 – T-01.11 : une adresse mal formée donne la page générale, sans détail technique")
    void pageGenerale() throws Exception {
        verifier(lire("/offres/abc"), 400, "Une erreur est survenue");
    }

    private void verifier(HttpResponse<String> reponse, int statut, String titre) {
        assertThat(reponse.statusCode()).isEqualTo(statut);
        assertThat(reponse.body()).contains(titre, "lang=\"fr\"")
                .doesNotContain("Exception", "org.springframework", "Whitelabel");
    }

    private HttpResponse<String> lire(String chemin) throws Exception {
        return navigateur.send(HttpRequest.newBuilder(adresse(chemin)).header("Accept", "text/html").build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private URI adresse(String chemin) {
        return URI.create("http://localhost:" + port + chemin);
    }
}
