package fr.stageflow;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

/** Base commune des tests d'intégration : application complète, base vidée avant chaque test. */
@SpringBootTest(properties = "stageflow.demonstration.active=false")
@AutoConfigureMockMvc
@Import(JeuDeDonnees.class)
public abstract class SocleIntegration {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JeuDeDonnees donnees;

    @BeforeEach
    void viderLaBase() {
        donnees.reinitialiser();
    }

    /** Passe par le vrai formulaire de connexion et renvoie la session ouverte. */
    protected MockHttpSession connecter(String identifiant) throws Exception {
        return (MockHttpSession) mvc
                .perform(formLogin("/connexion").user("identifiant", identifiant)
                        .password("motDePasse", JeuDeDonnees.MOT_DE_PASSE))
                .andExpect(redirectedUrl("/"))
                .andReturn().getRequest().getSession(false);
    }
}
