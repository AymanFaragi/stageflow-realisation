package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.RETENUE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AccesAcceptationIT extends SocleAcceptation {

    @ParameterizedTest
    @ValueSource(strings = {"hugo.bernard", "paul.garnier", "claire.fontaine"})
    @DisplayName("CA-06.3 – T-06.13 : Hugo, Paul ou Claire ne peut accepter la candidature retenue de Lina (403)")
    void interditAAutrui(String identifiant) throws Exception {
        Long candidature = candidatureDans("lina.morel", offreAUnPoste("Développeur Java"), RETENUE);
        String avant = etatDesCandidatures() + etatDesOffres();

        accepter(candidature, connecter(identifiant)).andExpect(status().isForbidden());

        assertThat(etatDesCandidatures() + etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-06.3 – T-06.13 : un visiteur anonyme est envoyé à la page de connexion")
    void renvoieLAnonyme() throws Exception {
        Long candidature = candidatureDans("lina.morel", offreAUnPoste("Développeur Java"), RETENUE);
        String avant = etatDesCandidatures();

        mvc.perform(post(acceptation(candidature)).with(csrf())).andExpect(redirectedUrlPattern("**/connexion"));

        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-06.3 – T-06.13 : une acceptation sans jeton CSRF est refusée (403)")
    void exigeLeJetonCsrf() throws Exception {
        Long candidature = candidatureDans("lina.morel", offreAUnPoste("Développeur Java"), RETENUE);
        String avant = etatDesCandidatures();

        mvc.perform(post(acceptation(candidature)).session(connecter("lina.morel")))
                .andExpect(status().isForbidden());

        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-06.3 – T-06.13 : accepter une candidature inexistante donne 404")
    void signaleLObjetInexistant() throws Exception {
        accepter(999_999L, connecter("lina.morel")).andExpect(status().isNotFound());
    }
}
