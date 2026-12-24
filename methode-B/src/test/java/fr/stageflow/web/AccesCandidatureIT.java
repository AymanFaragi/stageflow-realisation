package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.domaine.StatutOffre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;

class AccesCandidatureIT extends SocleCandidature {

    private static final String AUCUNE = "[][]";

    @ParameterizedTest
    @ValueSource(strings = {LETTRE, ""})
    @DisplayName("CA-04.2 – T-04.10 : offre en brouillon, soumise ou de Gestion : 403, lettre valide ou non")
    void interditLesOffresInvisibles(String lettre) throws Exception {
        MockHttpSession lina = connecter("lina.morel");
        Long[] interdites = {donnees.brouillonDePaul("Architecte cloud"), donnees.offreSoumise("Développeur mobile"),
            donnees.offreGestion("Assistanat comptable", StatutOffre.PUBLIEE),
            donnees.offreGestion("Contrôle de gestion", StatutOffre.POURVUE)};

        for (Long offre : interdites) {
            candidater(offre, lettre, lina).andExpect(status().isForbidden());
        }
        assertThat(etatDesCandidatures()).isEqualTo(AUCUNE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"hugo.bernard", "marc.dubreuil", "paul.garnier", "claire.fontaine"})
    @DisplayName("CA-04.3 – T-04.11 : personne d'autre que Lina n'ouvre sa candidature par son adresse")
    void interditLaCandidatureDeLina(String identifiant) throws Exception {
        Long candidature = donnees.candidature("lina.morel", offrePubliee("Développeur Java"), SOUMISE);
        String adresse = CANDIDATURES + "/" + candidature;

        lire(adresse, connecter(identifiant)).andExpect(status().isForbidden());
        lire(adresse, connecter("lina.morel")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("CA-04.3 – T-04.11 : la candidature de Lina ne figure pas parmi celles de Hugo")
    void filtreLaListe() throws Exception {
        donnees.candidature("lina.morel", offrePubliee("Développeur Java"), SOUMISE);
        donnees.candidature("hugo.bernard", offrePubliee("Testeur logiciel"), SOUMISE);

        lire(CANDIDATURES, connecter("hugo.bernard")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Testeur logiciel")))
                .andExpect(content().string(not(containsString("Développeur Java"))));
    }

    @Test
    @DisplayName("CA-04.3 – T-04.12 : un visiteur anonyme est envoyé à la page de connexion")
    void renvoieLAnonyme() throws Exception {
        Long offre = offrePubliee("Développeur Java");
        Long candidature = donnees.candidature("lina.morel", offre, SOUMISE);
        String avant = etatDesCandidatures();

        for (String adresse : new String[] {CANDIDATURES, CANDIDATURES + "/" + candidature}) {
            mvc.perform(get(adresse)).andExpect(redirectedUrlPattern("**/connexion"));
        }
        mvc.perform(post(envoi(offre)).param("lettre", LETTRE).with(csrf()))
                .andExpect(redirectedUrlPattern("**/connexion"));
        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    @ParameterizedTest
    @ValueSource(strings = {"paul.garnier", "claire.fontaine"})
    @DisplayName("CA-04.2 – T-04.12 : un tuteur et un responsable ne candidatent pas")
    void interditLesAutresRoles(String identifiant) throws Exception {
        Long offre = offrePubliee("Développeur Java");
        MockHttpSession session = connecter(identifiant);

        candidater(offre, LETTRE, session).andExpect(status().isForbidden());
        candidater(offre, "", session).andExpect(status().isForbidden());
        candidater(999999L, LETTRE, session).andExpect(status().isForbidden());
        lire(CANDIDATURES, session).andExpect(status().isForbidden());
        assertThat(etatDesCandidatures()).isEqualTo(AUCUNE);
    }

    @Test
    @DisplayName("CA-04.2 – T-04.12 : sans jeton CSRF, l'envoi est refusé")
    void exigeLeJetonCsrf() throws Exception {
        Long offre = offrePubliee("Développeur Java");

        mvc.perform(post(envoi(offre)).param("lettre", LETTRE).session(connecter("lina.morel")))
                .andExpect(status().isForbidden());
        assertThat(etatDesCandidatures()).isEqualTo(AUCUNE);
    }

    @Test
    @DisplayName("CA-04.2, CA-04.3 – T-04.12 : une offre ou une candidature inexistante donne 404")
    void objetInexistant() throws Exception {
        MockHttpSession lina = connecter("lina.morel");

        candidater(999999L, LETTRE, lina).andExpect(status().isNotFound());
        candidater(999999L, "", lina).andExpect(status().isNotFound());
        lire(CANDIDATURES + "/999999", lina).andExpect(status().isNotFound());
    }
}
