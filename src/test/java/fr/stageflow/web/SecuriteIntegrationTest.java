package fr.stageflow.web;

import fr.stageflow.DonneesTest;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.security.UtilisateurDetailsService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * EF-01, EF-02, ENF-01 : authentification et vérification des droits côté serveur sur chaque requête.
 */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecuriteIntegrationTest {

    private static final String OFFRE_JAVA = "Développeur Java / Spring";
    private static final String OFFRE_DATA = "Analyste de données junior";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilisateurDetailsService comptes;
    @Autowired
    private DonneesTest donnees;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private CandidatureRepository candidatures;

    private RequestPostProcessor en(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }

    @Test
    void connexionAvecLesComptesDeDemonstration() throws Exception {
        for (String identifiant : new String[]{"etu.alice", "tuteur.nebula", "resp.info", "resp.gea",
                "tuteur.comptoir", "etu.emma"}) {
            mvc.perform(formLogin("/connexion").user("identifiant", identifiant)
                            .password("motDePasse", DonneesTest.MOT_DE_PASSE_DEMO))
                    .andExpect(authenticated().withUsername(identifiant))
                    .andExpect(redirectedUrl("/"));
        }
    }

    @Test
    void connexionRefuseeAvecUnMauvaisMotDePasse() throws Exception {
        mvc.perform(formLogin("/connexion").user("identifiant", "etu.alice").password("motDePasse", "faux"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/connexion?erreur"));
        mvc.perform(formLogin("/connexion").user("identifiant", "inconnu").password("motDePasse", "faux"))
                .andExpect(unauthenticated());
    }

    @Test
    void lesMotsDePasseSontStockesSousFormeDEmpreinte() {
        assertThat(donnees.utilisateur("etu.alice").getEmpreinteMotDePasse())
                .startsWith("$2a$").doesNotContain(DonneesTest.MOT_DE_PASSE_DEMO);
    }

    @Test
    void unVisiteurAnonymeEstRedirigeVersLaConnexion() throws Exception {
        mvc.perform(get("/etudiant/offres")).andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(get("/tuteur/offres")).andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(get("/")).andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(get("/connexion")).andExpect(status().isOk());
    }

    @Test
    void laccueilRedirigeSelonLeRole() throws Exception {
        mvc.perform(get("/").with(en("etu.alice"))).andExpect(redirectedUrl("/etudiant/offres"));
        mvc.perform(get("/").with(en("tuteur.nebula"))).andExpect(redirectedUrl("/tuteur/offres"));
        mvc.perform(get("/").with(en("resp.info"))).andExpect(redirectedUrl("/responsable/tableau-de-bord"));
        mvc.perform(get("/connexion").with(en("resp.info"))).andExpect(redirectedUrl("/"));
    }

    @Test
    void chaqueRoleNAccedeQuASonEspace() throws Exception {
        mvc.perform(get("/tuteur/offres").with(en("etu.alice"))).andExpect(status().isForbidden());
        mvc.perform(get("/responsable/tableau-de-bord").with(en("etu.alice"))).andExpect(status().isForbidden());
        mvc.perform(get("/etudiant/offres").with(en("tuteur.nebula"))).andExpect(status().isForbidden());
        mvc.perform(get("/responsable/offres").with(en("tuteur.nebula"))).andExpect(status().isForbidden());
        mvc.perform(get("/tuteur/offres").with(en("resp.info"))).andExpect(status().isForbidden());
        mvc.perform(get("/etudiant/candidatures").with(en("resp.info"))).andExpect(status().isForbidden());
    }

    @Test
    void unTuteurNAccedeQuAuxOffresDeSonEntreprise() throws Exception {
        Long data = donnees.offre(OFFRE_DATA).getId(); // offre de Comptoir Numérique
        mvc.perform(get("/tuteur/offres/" + data).with(en("tuteur.comptoir"))).andExpect(status().isOk());
        mvc.perform(get("/tuteur/offres/" + data).with(en("tuteur.nebula"))).andExpect(status().isForbidden());
        Long candidature = donnees.candidature("etu.alice", OFFRE_DATA).getId();
        mvc.perform(get("/tuteur/candidatures/" + candidature).with(en("tuteur.nebula")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/tuteur/candidatures/" + candidature + "/retenir").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(status().isForbidden());
        assertThat(candidatures.findById(candidature).orElseThrow().getStatut()).isEqualTo(StatutCandidature.EN_ETUDE);
    }

    @Test
    void unTuteurNeModifiePasLOffreDUneAutreEntreprise() throws Exception {
        Long brouillon = donnees.offre("Chargé de communication").getId(); // Comptoir, brouillon
        mvc.perform(post("/tuteur/offres/" + brouillon + "/soumettre").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/tuteur/offres/" + brouillon + "/modifier").with(en("tuteur.nebula")).with(csrf())
                        .param("titre", "Pirate").param("description", "D").param("filiereId", "1")
                        .param("dureeSemaines", "4").param("lieu", "Lyon").param("nombrePostes", "1"))
                .andExpect(status().isForbidden());
        assertThat(offres.findById(brouillon).orElseThrow().getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offres.findById(brouillon).orElseThrow().getTitre()).isEqualTo("Chargé de communication");
    }

    @Test
    void unResponsableNAccedeQuAuxOffresDeSaFiliere() throws Exception {
        Long linux = donnees.offre("Administrateur systèmes Linux").getId(); // INFO, soumise
        mvc.perform(get("/responsable/offres/" + linux).with(en("resp.info"))).andExpect(status().isOk());
        mvc.perform(get("/responsable/offres/" + linux).with(en("resp.gea"))).andExpect(status().isForbidden());
        mvc.perform(post("/responsable/offres/" + linux + "/publier").with(en("resp.gea")).with(csrf()))
                .andExpect(status().isForbidden());
        assertThat(offres.findById(linux).orElseThrow().getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }

    @Test
    void unEtudiantNAccedeQuASesCandidaturesEtAuxOffresDeSaFiliere() throws Exception {
        Long candidatureAlice = donnees.candidature("etu.alice", OFFRE_JAVA).getId();
        mvc.perform(get("/etudiant/candidatures/" + candidatureAlice).with(en("etu.alice"))).andExpect(status().isOk());
        mvc.perform(get("/etudiant/candidatures/" + candidatureAlice).with(en("etu.bruno")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/etudiant/candidatures/" + candidatureAlice + "/retirer").with(en("etu.bruno")).with(csrf()))
                .andExpect(status().isForbidden());

        Long java = donnees.offre(OFFRE_JAVA).getId();
        mvc.perform(get("/etudiant/offres/" + java).with(en("etu.emma"))).andExpect(status().isForbidden());
        mvc.perform(post("/etudiant/offres/" + java + "/candidater").with(en("etu.emma")).with(csrf())
                .param("lettreMotivation", "Bonjour")).andExpect(status().isForbidden());
        Long brouillon = donnees.offre("Application mobile de réservation").getId();
        mvc.perform(get("/etudiant/offres/" + brouillon).with(en("etu.alice"))).andExpect(status().isForbidden());
    }

    @Test
    void lesRequetesModifiantesExigentLeJetonCsrf() throws Exception {
        Long candidatureAlice = donnees.candidature("etu.alice", OFFRE_JAVA).getId();
        mvc.perform(post("/etudiant/candidatures/" + candidatureAlice + "/retirer").with(en("etu.alice")))
                .andExpect(status().isForbidden());
        assertThat(candidatures.findById(candidatureAlice).orElseThrow().getStatut())
                .isEqualTo(StatutCandidature.SOUMISE);
    }

    @Test
    void ressourceInexistanteEtParametreInvalide() throws Exception {
        mvc.perform(get("/etudiant/offres/999999").with(en("etu.alice"))).andExpect(status().isNotFound());
        mvc.perform(get("/etudiant/offres/abc").with(en("etu.alice"))).andExpect(status().isBadRequest());
    }
}
