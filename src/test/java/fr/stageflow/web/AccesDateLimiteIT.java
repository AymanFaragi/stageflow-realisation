package fr.stageflow.web;

import static fr.stageflow.domaine.StatutOffre.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

class AccesDateLimiteIT extends SocleDateLimite {

    @Test
    @DisplayName("CA-09.1, CA-09.3 – T-09.13 : un visiteur anonyme ne fixe ni ne soumet une date limite")
    void anonyme() throws Exception {
        Long id = donnees.brouillonDePaul(TITRE, LE_9_AVRIL);
        String avant = etatDesOffres();

        mvc.perform(post(OFFRES).params(saisie()).with(csrf())).andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(post(page(id) + "/modifier").params(saisie("dateLimite", "2027-05-01"))
                .param("version", Long.toString(version(id))).with(csrf()))
                .andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(post(page(id) + "/soumettre").with(csrf())).andExpect(redirectedUrlPattern("**/connexion"));

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-09.1, CA-09.3 – T-09.13 : Lina, étudiante, ne crée, ne modifie, ne soumet ni ne publie une offre")
    void mauvaisRole() throws Exception {
        Long id = donnees.brouillonDePaul(TITRE, LE_9_AVRIL);
        Long soumise = donnees.offreSoumise("Soumise", LE_9_AVRIL);
        MockHttpSession lina = connecter("lina.morel");
        String avant = etatDesOffres();

        creer(saisie(), lina).andExpect(status().isForbidden());
        modifier(id, saisie("dateLimite", "2027-05-01"), version(id), lina).andExpect(status().isForbidden());
        soumettre(id, lina).andExpect(status().isForbidden());
        publier(soumise, lina).andExpect(status().isForbidden());

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-09.1, CA-09.3 – T-09.13 : Marc ne touche pas à l'offre de Paul, Yves ne publie pas pour Claire")
    void ressourceDAutrui() throws Exception {
        Long brouillon = donnees.brouillonDePaul(TITRE, LE_9_AVRIL);
        Long soumise = donnees.offreInformatique("Soumise", SOUMISE, LE_9_AVRIL);
        MockHttpSession marc = connecter("marc.dubreuil");
        String avant = etatDesOffres();

        modifier(brouillon, saisie("dateLimite", "2027-05-01"), version(brouillon), marc)
                .andExpect(status().isForbidden());
        soumettre(brouillon, marc).andExpect(status().isForbidden());
        publier(soumise, connecter("yves.marchand")).andExpect(status().isForbidden());

        assertThat(etatDesOffres()).isEqualTo(avant);
    }
}
