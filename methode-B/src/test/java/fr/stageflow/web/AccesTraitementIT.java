package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.domaine.StatutCandidature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;

class AccesTraitementIT extends SocleTraitement {

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "EN_ETUDE"})
    @DisplayName("CA-05.3 – T-05.10 : Marc, d'une autre entreprise, ne lit ni ne traite la candidature (403)")
    void interditLAutreEntreprise(StatutCandidature statut) throws Exception {
        Long offre = offrePubliee("Développeur Java");
        Long candidature = candidatureDans("lina.morel", offre, statut);
        verifierInterdit(candidature, connecter("marc.dubreuil"));
    }

    @Test
    @DisplayName("CA-05.3 – T-05.10 : Marc ne voit pas les candidatures de l'offre de Novatek")
    void cacheLaListeAMarc() throws Exception {
        Long offre = offrePubliee("Développeur Java");
        candidatureDans("lina.morel", offre, SOUMISE);
        MockHttpSession marc = connecter("marc.dubreuil");

        lire(page(offre), marc).andExpect(status().isForbidden())
                .andExpect(content().string(not(containsString("Lina Morel"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"lina.morel", "claire.fontaine"})
    @DisplayName("CA-05.3 – T-05.11 : Lina et Claire ne lisent ni ne traitent la candidature (403)")
    void interditLesAutresRoles(String identifiant) throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), EN_ETUDE);
        verifierInterdit(candidature, connecter(identifiant));
    }

    @Test
    @DisplayName("CA-05.3 – T-05.11 : un visiteur anonyme est envoyé à la page de connexion")
    void renvoieLAnonyme() throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), SOUMISE);
        String avant = etatDesCandidatures();

        mvc.perform(get(RECUES + candidature)).andExpect(redirectedUrlPattern("**/connexion"));
        for (String action : ACTIONS) {
            mvc.perform(post(RECUES + candidature + "/" + action).with(csrf()))
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }
        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-05.3 – T-05.11 : une action sans jeton CSRF est refusée (403)")
    void exigeLeJetonCsrf() throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), SOUMISE);
        MockHttpSession paul = connecter("paul.garnier");
        String avant = etatDesCandidatures();

        for (String action : ACTIONS) {
            mvc.perform(post(RECUES + candidature + "/" + action).session(paul)).andExpect(status().isForbidden());
        }
        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-05.3 – T-05.11 : une candidature inexistante donne 404")
    void signaleLObjetInexistant() throws Exception {
        MockHttpSession paul = connecter("paul.garnier");

        lire(RECUES + 999_999, paul).andExpect(status().isNotFound());
        for (String action : ACTIONS) {
            agir(999_999L, action, paul).andExpect(status().isNotFound());
        }
    }

    private void verifierInterdit(Long candidature, MockHttpSession session) throws Exception {
        String avant = etatDesCandidatures();

        lire(RECUES + candidature, session).andExpect(status().isForbidden())
                .andExpect(content().string(not(containsString("Lettre fictive"))));
        for (String action : ACTIONS) {
            agir(candidature, action, session).andExpect(status().isForbidden());
        }
        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }
}
