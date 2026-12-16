package fr.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;

class AccesEntrepriseIT extends SocleEntreprise {

    private static final Long INEXISTANTE = 999999L;

    private Long id;
    private String avant;

    @BeforeEach
    void creerUnBrouillon() {
        id = donnees.brouillonDePaul("Développeur Java");
        avant = etatDesOffres();
    }

    @Test
    @DisplayName("CA-02.3 – T-02.12 : Marc ne lit, ne modifie ni ne soumet une offre de Novatek")
    void interditUneAutreEntreprise() throws Exception {
        MockHttpSession marc = connecter("marc.dubreuil");

        verifierChaqueActionSurLOffre(id, marc, 403);
        lire(OFFRES, marc).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Développeur Java"))));
        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @ParameterizedTest
    @ValueSource(strings = {"lina.morel", "claire.fontaine"})
    @DisplayName("CA-02.3 – T-02.13 : un étudiant et un responsable n'ont accès à aucune page du tuteur")
    void interditLesAutresRoles(String identifiant) throws Exception {
        MockHttpSession session = connecter(identifiant);

        lire(OFFRES, session).andExpect(status().isForbidden());
        lire(OFFRES + "/nouvelle", session).andExpect(status().isForbidden());
        creer(saisie(), session).andExpect(status().isForbidden());
        creer(saisie("titre", ""), session).andExpect(status().isForbidden());
        verifierChaqueActionSurLOffre(id, session, 403);
        verifierChaqueActionSurLOffre(INEXISTANTE, session, 403);
        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-02.3 – T-02.14 : un visiteur anonyme est envoyé à la page de connexion")
    void renvoieLAnonyme() throws Exception {
        for (String adresse : List.of(OFFRES, OFFRES + "/nouvelle", page(id), page(id) + "/modifier")) {
            mvc.perform(get(adresse)).andExpect(redirectedUrlPattern("**/connexion"));
        }
        for (String adresse : adressesDEnvoi()) {
            mvc.perform(post(adresse).params(saisie()).param("version", "0").with(csrf()))
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }
        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-02.3 – T-02.14 : un envoi sans jeton CSRF est refusé")
    void exigeLeJetonCsrf() throws Exception {
        MockHttpSession paul = connecter("paul.garnier");

        for (String adresse : adressesDEnvoi()) {
            mvc.perform(post(adresse).params(saisie()).param("version", "0").session(paul))
                    .andExpect(status().isForbidden());
        }
        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-02.3 – T-02.14 : une offre inexistante donne 404 au tuteur")
    void offreInexistante() throws Exception {
        verifierChaqueActionSurLOffre(INEXISTANTE, connecter("paul.garnier"), 404);
    }

    private List<String> adressesDEnvoi() {
        return List.of(OFFRES, page(id) + "/modifier", page(id) + "/soumettre");
    }

    private void verifierChaqueActionSurLOffre(Long offre, MockHttpSession session, int attendu) throws Exception {
        lire(page(offre), session).andExpect(status().is(attendu));
        lire(page(offre) + "/modifier", session).andExpect(status().is(attendu));
        modifier(offre, saisie(), 0, session).andExpect(status().is(attendu));
        modifier(offre, saisie("titre", ""), 0, session).andExpect(status().is(attendu));
        soumettre(offre, session).andExpect(status().is(attendu));
    }
}
