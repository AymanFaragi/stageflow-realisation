package fr.stageflow.web;

import static fr.stageflow.domaine.StatutOffre.BROUILLON;
import static fr.stageflow.domaine.StatutOffre.POURVUE;
import static fr.stageflow.domaine.StatutOffre.PUBLIEE;
import static fr.stageflow.domaine.StatutOffre.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.SocleIntegration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.userdetails.UserDetails;

class AccesIT extends SocleIntegration {

    @ParameterizedTest
    @ValueSource(strings = {"lina.morel", "inconnu"})
    @DisplayName("CA-01.3 – T-01.8 : mot de passe faux et identifiant inconnu donnent le même message")
    void refuseLaConnexion(String identifiant) throws Exception {
        MockHttpSession session = (MockHttpSession) mvc
                .perform(formLogin("/connexion").user("identifiant", identifiant).password("motDePasse", "faux"))
                .andExpect(redirectedUrl("/connexion?erreur"))
                .andReturn().getRequest().getSession();

        mvc.perform(get("/connexion?erreur").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Identifiant ou mot de passe incorrect")));
        mvc.perform(get("/offres").session(session)).andExpect(redirectedUrlPattern("**/connexion"));
    }

    @Test
    @DisplayName("CA-01.1 – T-01.6 : l'identifiant est accepté avec des majuscules")
    void accepteLesMajuscules() throws Exception {
        assertThat(connecter("Lina.Morel")).isNotNull();
    }

    @Test
    @DisplayName("ENF-01 – T-01.6 : le mot de passe haché ne reste pas dans la session")
    void effaceLeMotDePasseDeLaSession() throws Exception {
        MockHttpSession session = connecter("lina.morel");

        SecurityContext contexte = (SecurityContext) session.getAttribute("SPRING_SECURITY_CONTEXT");
        UserDetails lina = (UserDetails) contexte.getAuthentication().getPrincipal();
        assertThat(lina.getUsername()).isEqualTo("lina.morel");
        assertThat(lina.getPassword()).isNull();
    }

    @Test
    @DisplayName("CA-01.3 – T-01.9 : un visiteur anonyme est envoyé à la page de connexion")
    void renvoieLAnonyme() throws Exception {
        Long publiee = donnees.offreInformatique("Testeur logiciel", "Recette", "Orléans", PUBLIEE);

        for (String adresse : new String[] {"/", "/offres", "/offres/" + publiee, "/offres/999999", "/autre"}) {
            mvc.perform(get(adresse))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/connexion"));
        }
    }

    @Test
    @DisplayName("CA-01.3 – T-01.10 : Lina ne lit ni une offre de Gestion ni une offre non publiée")
    void interditLesOffresInvisibles() throws Exception {
        MockHttpSession lina = connecter("lina.morel");
        Long[] interdites = {
                donnees.offreGestion("Assistanat comptable", PUBLIEE),
                donnees.offreInformatique("Architecte cloud", "Plans", "Orléans", BROUILLON),
                donnees.offreInformatique("Développeur mobile", "Applications", "Tours", SOUMISE),
                donnees.offreInformatique("Support technique", "Aide", "Orléans", POURVUE)};

        for (Long id : interdites) {
            mvc.perform(get("/offres/{id}", id).session(lina)).andExpect(status().isForbidden());
        }
    }

    @Test
    @DisplayName("CA-01.3 – T-01.11 : une offre inexistante donne 404")
    void offreInexistante() throws Exception {
        mvc.perform(get("/offres/999999").session(connecter("lina.morel"))).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"paul.garnier", "claire.fontaine"})
    @DisplayName("CA-01.3 – T-01.12 : un tuteur et un responsable n'accèdent pas aux pages de l'étudiant")
    void interditLesAutresRoles(String identifiant) throws Exception {
        Long publiee = donnees.offreInformatique("Testeur logiciel", "Recette", "Orléans", PUBLIEE);
        MockHttpSession session = connecter(identifiant);

        mvc.perform(get("/").session(session)).andExpect(status().isOk());
        for (String adresse : new String[] {"/offres", "/offres/" + publiee, "/offres/999999"}) {
            mvc.perform(get(adresse).session(session)).andExpect(status().isForbidden());
        }
    }

    @Test
    @DisplayName("CA-01.3 – T-01.13 : la déconnexion ferme la session, seulement avec un jeton CSRF")
    void deconnecte() throws Exception {
        MockHttpSession session = connecter("lina.morel");

        mvc.perform(post("/deconnexion").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/offres").session(session)).andExpect(status().isOk());

        mvc.perform(post("/deconnexion").session(session).with(csrf()))
                .andExpect(redirectedUrl("/connexion?deconnexion"));
        assertThat(session.isInvalid()).isTrue();
    }
}
