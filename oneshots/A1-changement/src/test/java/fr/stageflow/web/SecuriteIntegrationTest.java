package fr.stageflow.web;

import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.repository.UtilisateurRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EF-01, EF-02 et ENF-01 : authentification et contrôles d'accès vérifiés côté serveur. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecuriteIntegrationTest {

    /** Mot de passe des comptes de démonstration fictifs (documenté dans le README). */
    static final String DEMO = "Stage2026!";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private OffreRepository offreRepository;
    @Autowired
    private CandidatureRepository candidatureRepository;
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private Offre offre(String titre) {
        return offreRepository.findAll().stream().filter(o -> o.getTitre().equals(titre)).findFirst().orElseThrow();
    }

    private Long candidatureDe(String identifiant) {
        Utilisateur u = utilisateurRepository.findByIdentifiant(identifiant).orElseThrow();
        return candidatureRepository.findByEtudiantOrderByDateCandidatureDescIdDesc(u).get(0).getId();
    }

    @Test
    void connexionAvecLesComptesDeDemonstration() throws Exception {
        for (String identifiant : new String[]{"alice.martin", "julien.mercier", "helene.rousseau"}) {
            mvc.perform(formLogin("/connexion").user("identifiant", identifiant).password("motDePasse", DEMO))
                    .andExpect(authenticated().withUsername(identifiant))
                    .andExpect(redirectedUrl("/"));
        }
    }

    @Test
    void connexionRefuseeAvecUnMauvaisMotDePasse() throws Exception {
        mvc.perform(formLogin("/connexion").user("identifiant", "alice.martin").password("motDePasse", "faux"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/connexion?erreur"));
    }

    @Test
    void lesMotsDePasseSontStockesSousFormeDEmpreinteBCrypt() {
        assertThat(utilisateurRepository.findAll())
                .allSatisfy(u -> assertThat(u.getEmpreinteMotDePasse()).startsWith("$2a$").isNotEqualTo(DEMO));
    }

    @Test
    void lesPagesSontInaccessiblesSansConnexion() throws Exception {
        mvc.perform(get("/etudiant/offres")).andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(get("/tuteur/offres")).andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(get("/responsable/tableau-de-bord")).andExpect(redirectedUrlPattern("**/connexion"));
        mvc.perform(get("/connexion")).andExpect(status().isOk());
    }

    @Test
    @WithUserDetails("alice.martin")
    void lAccueilRedirigeSelonLeRole() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/etudiant/offres"));
        mvc.perform(get("/connexion")).andExpect(redirectedUrl("/"));
    }

    @Test
    @WithUserDetails("alice.martin")
    void unEtudiantNAccedePasAuxEspacesDesAutresRoles() throws Exception {
        mvc.perform(get("/tuteur/offres")).andExpect(status().isForbidden());
        mvc.perform(get("/responsable/tableau-de-bord")).andExpect(status().isForbidden());
        mvc.perform(post("/responsable/offres/1/publier").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("alice.martin")
    void unEtudiantNAccedeQuASesPropresCandidatures() throws Exception {
        mvc.perform(get("/etudiant/candidatures/" + candidatureDe("alice.martin"))).andExpect(status().isOk());
        Long candidatureDeBruno = candidatureDe("bruno.petit");
        mvc.perform(get("/etudiant/candidatures/" + candidatureDeBruno)).andExpect(status().isForbidden());
        mvc.perform(post("/etudiant/candidatures/" + candidatureDeBruno + "/retirer").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("alice.martin")
    void unEtudiantNeVoitPasLesOffresDUneAutreFiliereNiLesBrouillons() throws Exception {
        mvc.perform(get("/etudiant/offres/" + offre("Assistant comptable").getId())).andExpect(status().isForbidden());
        mvc.perform(get("/etudiant/offres/" + offre("Analyste de données").getId())).andExpect(status().isForbidden());
        mvc.perform(post("/etudiant/offres/" + offre("Assistant comptable").getId() + "/candidater")
                .with(csrf()).param("lettreMotivation", "Bonjour")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("julien.mercier")
    void unTuteurNAccedeQuAuxOffresDeSonEntreprise() throws Exception {
        mvc.perform(get("/tuteur/offres/" + offre("Développeur Java / Spring Boot").getId()))
                .andExpect(status().isOk());
        Offre offreValoris = offre("Développeur web front-end");
        mvc.perform(get("/tuteur/offres/" + offreValoris.getId())).andExpect(status().isForbidden());
        mvc.perform(post("/tuteur/offres/" + offreValoris.getId() + "/soumettre").with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/tuteur/candidatures/" + candidatureDe("emma.moreau"))).andExpect(status().isForbidden());
        mvc.perform(post("/tuteur/candidatures/" + candidatureDe("emma.moreau") + "/statut").with(csrf())
                .param("statut", "REFUSEE")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("marc.fontaine")
    void unResponsableNAccedeQuAuxOffresDeSaFiliere() throws Exception {
        mvc.perform(get("/responsable/offres/" + offre("Assistant comptable").getId())).andExpect(status().isOk());
        Offre offreInfo = offre("Assistant DevOps");
        assertThat(offreInfo.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        mvc.perform(get("/responsable/offres/" + offreInfo.getId())).andExpect(status().isForbidden());
        mvc.perform(post("/responsable/offres/" + offreInfo.getId() + "/publier").with(csrf()))
                .andExpect(status().isForbidden());
        assertThat(offreRepository.findById(offreInfo.getId()).orElseThrow().getStatut())
                .isEqualTo(StatutOffre.SOUMISE);
    }

    @Test
    @WithUserDetails("helene.rousseau")
    void lesFormulairesExigentUnJetonCsrf() throws Exception {
        Offre offreInfo = offre("Assistant DevOps");
        mvc.perform(post("/responsable/offres/" + offreInfo.getId() + "/publier")).andExpect(status().isForbidden());
        assertThat(offreRepository.findById(offreInfo.getId()).orElseThrow().getStatut())
                .isEqualTo(StatutOffre.SOUMISE);
    }

    @Test
    @WithUserDetails("helene.rousseau")
    void ressourceInexistanteOuParametreInvalide() throws Exception {
        mvc.perform(get("/responsable/offres/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/responsable/offres/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/responsable/offres").param("statut", "INCONNU")).andExpect(status().isBadRequest());
    }
}
