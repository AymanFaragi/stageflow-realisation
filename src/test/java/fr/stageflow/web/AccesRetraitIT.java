package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AccesRetraitIT extends SocleRetrait {

    @ParameterizedTest
    @ValueSource(strings = {"hugo.bernard", "paul.garnier", "claire.fontaine"})
    @DisplayName("CA-07.2 – T-07.7 : Hugo, Paul ou Claire ne peut retirer la candidature de Lina (403)")
    void interditAAutrui(String identifiant) throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), SOUMISE);
        String avant = etatDesCandidatures();

        retirer(candidature, connecter(identifiant)).andExpect(status().isForbidden());

        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-07.2 – T-07.7 : un visiteur anonyme est envoyé à la page de connexion")
    void renvoieLAnonyme() throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), SOUMISE);
        String avant = etatDesCandidatures();

        mvc.perform(post(retrait(candidature)).with(csrf())).andExpect(redirectedUrlPattern("**/connexion"));

        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-07.2 – T-07.7 : un retrait sans jeton CSRF est refusé (403)")
    void exigeLeJetonCsrf() throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), SOUMISE);
        String avant = etatDesCandidatures();

        mvc.perform(post(retrait(candidature)).session(connecter("lina.morel"))).andExpect(status().isForbidden());

        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-07.2 – T-07.7 : retirer une candidature inexistante donne 404")
    void signaleLObjetInexistant() throws Exception {
        retirer(999_999L, connecter("lina.morel")).andExpect(status().isNotFound());
    }
}
