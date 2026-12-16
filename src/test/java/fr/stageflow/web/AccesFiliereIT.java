package fr.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.domaine.StatutOffre;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;

class AccesFiliereIT extends SocleFiliere {

    private static final Long INEXISTANTE = 999999L;

    @Test
    @DisplayName("CA-03.3 – T-03.11 : Claire ne lit, ne publie ni ne refuse un brouillon de sa filière")
    void interditLesBrouillons() throws Exception {
        Long id = donnees.brouillonDePaul("Développeur Java");

        verifierChaqueAction(id, connecter("claire.fontaine"), 403);
    }

    @Test
    @DisplayName("CA-03.3 – T-03.11 : Yves ne lit, ne publie ni ne refuse une offre soumise à Informatique")
    void interditUneAutreFiliere() throws Exception {
        Long id = donnees.offreSoumise("Développeur Java");

        verifierChaqueAction(id, connecter("yves.marchand"), 403);
    }

    @ParameterizedTest
    @ValueSource(strings = {"paul.garnier", "lina.morel"})
    @DisplayName("CA-03.3 – T-03.12 : un tuteur et un étudiant n'ont accès à aucune page du responsable")
    void interditLesAutresRoles(String identifiant) throws Exception {
        MockHttpSession session = connecter(identifiant);

        lire(OFFRES_FILIERE, session).andExpect(status().isForbidden());
        verifierChaqueAction(donnees.offreSoumise("Développeur Java"), session, 403);
        verifierChaqueAction(INEXISTANTE, session, 403);
    }

    @Test
    @DisplayName("CA-03.3 – T-03.13 : un visiteur anonyme est envoyé à la page de connexion")
    void renvoieLAnonyme() throws Exception {
        Long id = donnees.offreSoumise("Développeur Java");
        String avant = etatDesOffres();

        for (String adresse : List.of(OFFRES_FILIERE, decision(id))) {
            mvc.perform(get(adresse)).andExpect(redirectedUrlPattern("**/connexion"));
        }
        for (String adresse : adressesDEnvoi(id)) {
            mvc.perform(post(adresse).param("motif", MOTIF).with(csrf()))
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }
        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-03.3 – T-03.13 : une décision sans jeton CSRF est refusée")
    void exigeLeJetonCsrf() throws Exception {
        Long id = donnees.offreSoumise("Développeur Java");
        MockHttpSession claire = connecter("claire.fontaine");
        String avant = etatDesOffres();

        for (String adresse : adressesDEnvoi(id)) {
            mvc.perform(post(adresse).param("motif", MOTIF).session(claire)).andExpect(status().isForbidden());
        }
        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-03.3 – T-03.13 : une offre inexistante donne 404 au responsable")
    void offreInexistante() throws Exception {
        verifierChaqueAction(INEXISTANTE, connecter("claire.fontaine"), 404);
    }

    @ParameterizedTest
    @CsvSource({"paul.garnier,/entreprise/offres/", "claire.fontaine,/filiere/offres/"})
    @DisplayName("CA-03.3 – T-03.14 : supprimer, dépublier ou clore une offre publiée n'existe pas")
    void neProposeAucuneAutreAction(String identifiant, String base) throws Exception {
        Long id = donnees.offreInformatique("Développeur Java", "Projet", "Orléans", StatutOffre.PUBLIEE);
        MockHttpSession session = connecter(identifiant);
        String avant = etatDesOffres();

        for (String action : List.of("", "/supprimer", "/depublier", "/clore")) {
            int reponse = mvc.perform(post(base + id + action).session(session).with(csrf()))
                    .andReturn().getResponse().getStatus();
            assertThat(reponse).as(action).isIn(404, 405);
        }
        mvc.perform(delete(base + id).session(session).with(csrf())).andExpect(status().isMethodNotAllowed());
        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    private static List<String> adressesDEnvoi(Long id) {
        return List.of(decision(id) + "/publier", decision(id) + "/refuser");
    }

    private void verifierChaqueAction(Long id, MockHttpSession session, int attendu) throws Exception {
        String avant = etatDesOffres();
        lire(decision(id), session).andExpect(status().is(attendu));
        publier(id, session).andExpect(status().is(attendu));
        refuser(id, MOTIF, session).andExpect(status().is(attendu));
        refuser(id, "", session).andExpect(status().is(attendu));
        assertThat(etatDesOffres()).isEqualTo(avant);
    }
}
