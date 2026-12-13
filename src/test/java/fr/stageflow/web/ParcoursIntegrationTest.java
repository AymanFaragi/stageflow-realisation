package fr.stageflow.web;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TypeObjet;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.HistoriqueStatutRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.repository.UtilisateurRepository;
import fr.stageflow.security.UtilisateurConnecte;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Parcours métier complet via la couche web, la sécurité et la base H2. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ParcoursIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private FiliereRepository filiereRepository;
    @Autowired
    private OffreRepository offreRepository;
    @Autowired
    private CandidatureRepository candidatureRepository;
    @Autowired
    private HistoriqueStatutRepository historiqueRepository;

    private RequestPostProcessor en(String identifiant) {
        Utilisateur u = utilisateurRepository.findByIdentifiant(identifiant).orElseThrow();
        return user(new UtilisateurConnecte(u));
    }

    private Long idFiliere(String code) {
        return filiereRepository.findByCode(code).orElseThrow().getId();
    }

    private Offre derniereOffreDe(String titre) {
        return offreRepository.findAll().stream().filter(o -> o.getTitre().equals(titre))
                .reduce((a, b) -> b).orElseThrow();
    }

    @Test
    void cycleCompletDUneOffreEtDeSesCandidatures() throws Exception {
        // EF-03 : création en brouillon
        mvc.perform(post("/tuteur/offres").with(en("julien.mercier")).with(csrf())
                        .param("titre", "Stage intégration continue")
                        .param("description", "Pipeline CI/CD et tests")
                        .param("filiereId", idFiliere("INFO").toString())
                        .param("dureeSemaines", "10")
                        .param("lieu", "Grenoble")
                        .param("nombrePostes", "1"))
                .andExpect(status().is3xxRedirection());
        Offre offre = derniereOffreDe("Stage intégration continue");
        Long id = offre.getId();
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);

        // un autre tuteur de la même entreprise peut la modifier
        mvc.perform(post("/tuteur/offres/" + id).with(en("lucas.faure")).with(csrf())
                        .param("titre", "Stage intégration continue")
                        .param("description", "Pipeline CI/CD, tests et supervision")
                        .param("filiereId", idFiliere("INFO").toString())
                        .param("dureeSemaines", "12")
                        .param("lieu", "Grenoble")
                        .param("nombrePostes", "1"))
                .andExpect(redirectedUrl("/tuteur/offres/" + id));
        assertThat(offre.getDureeSemaines()).isEqualTo(12);

        // soumission, refus avec motif, retour en brouillon (EF-04)
        mvc.perform(post("/tuteur/offres/" + id + "/soumettre").with(en("julien.mercier")).with(csrf()))
                .andExpect(flash().attributeExists("succes"));
        mvc.perform(post("/responsable/offres/" + id + "/refuser").with(en("helene.rousseau")).with(csrf())
                        .param("motif", ""))
                .andExpect(flash().attribute("erreur", "Le motif du refus est obligatoire."));
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        mvc.perform(post("/responsable/offres/" + id + "/refuser").with(en("helene.rousseau")).with(csrf())
                        .param("motif", "Préciser les technologies"))
                .andExpect(flash().attributeExists("succes"));
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        mvc.perform(get("/tuteur/offres/" + id).with(en("julien.mercier")))
                .andExpect(content().string(containsString("Préciser les technologies")));

        // re-soumission et publication
        mvc.perform(post("/tuteur/offres/" + id + "/soumettre").with(en("julien.mercier")).with(csrf()));
        mvc.perform(post("/responsable/offres/" + id + "/publier").with(en("helene.rousseau")).with(csrf()))
                .andExpect(flash().attributeExists("succes"));
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);

        // une offre publiée n'est plus modifiable
        mvc.perform(get("/tuteur/offres/" + id + "/modifier").with(en("julien.mercier")))
                .andExpect(redirectedUrl("/tuteur/offres/" + id)).andExpect(flash().attributeExists("erreur"));

        // EF-05 : recherche par mot-clé et lieu
        mvc.perform(get("/etudiant/offres").with(en("dylan.robert"))
                        .param("motCle", "INTÉGRATION").param("lieu", "greno"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("offres", List.of(offre)));

        // EF-06 : candidature de Dylan
        mvc.perform(post("/etudiant/offres/" + id + "/candidater").with(en("dylan.robert")).with(csrf())
                        .param("lettreMotivation", "Très motivé par l'automatisation."))
                .andExpect(status().is3xxRedirection());
        Utilisateur dylan = utilisateurRepository.findByIdentifiant("dylan.robert").orElseThrow();
        Candidature candidature = candidatureRepository.findByOffreAndEtudiant(offre, dylan).orElseThrow();

        // deuxième candidature à la même offre refusée
        mvc.perform(post("/etudiant/offres/" + id + "/candidater").with(en("dylan.robert")).with(csrf())
                        .param("lettreMotivation", "Encore"))
                .andExpect(redirectedUrl("/etudiant/offres/" + id))
                .andExpect(flash().attribute("erreur", "Vous avez déjà candidaté à cette offre."));

        // candidature de Bruno sur la même offre
        mvc.perform(post("/etudiant/offres/" + id + "/candidater").with(en("bruno.petit")).with(csrf())
                .param("lettreMotivation", "Bonjour"));

        // EF-07 : traitement par le tuteur ; un saut de statut est refusé
        Long cid = candidature.getId();
        mvc.perform(post("/tuteur/candidatures/" + cid + "/statut").with(en("julien.mercier")).with(csrf())
                        .param("statut", "RETENUE"))
                .andExpect(flash().attributeExists("erreur"));
        mvc.perform(post("/tuteur/candidatures/" + cid + "/statut").with(en("julien.mercier")).with(csrf())
                .param("statut", "EN_ETUDE"));
        mvc.perform(post("/tuteur/candidatures/" + cid + "/statut").with(en("julien.mercier")).with(csrf())
                .param("statut", "RETENUE"));
        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.RETENUE);

        // EF-09 : une candidature retenue ne peut pas être retirée
        mvc.perform(post("/etudiant/candidatures/" + cid + "/retirer").with(en("dylan.robert")).with(csrf()))
                .andExpect(flash().attributeExists("erreur"));

        // EF-08 : acceptation → offre pourvue, candidature de Bruno refusée automatiquement
        mvc.perform(post("/etudiant/candidatures/" + cid + "/accepter").with(en("dylan.robert")).with(csrf()))
                .andExpect(flash().attributeExists("succes"));
        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
        Utilisateur bruno = utilisateurRepository.findByIdentifiant("bruno.petit").orElseThrow();
        assertThat(candidatureRepository.findByOffreAndEtudiant(offre, bruno).orElseThrow().getStatut())
                .isEqualTo(StatutCandidature.REFUSEE);

        // RG-02 : historique complet de l'offre
        List<HistoriqueStatut> histo = historiqueRepository
                .findByTypeObjetAndObjetIdOrderByDateChangementAscIdAsc(TypeObjet.OFFRE, id);
        assertThat(histo).extracting(HistoriqueStatut::getNouveauStatut)
                .containsExactly("BROUILLON", "SOUMISE", "BROUILLON", "SOUMISE", "PUBLIEE", "POURVUE");
        assertThat(histo.get(2).getAuteur().getIdentifiant()).isEqualTo("helene.rousseau");
        assertThat(histo).allSatisfy(h -> assertThat(h.getDateChangement()).isNotNull());

        // EF-10 : le tableau de bord INFO compte désormais Dylan comme placé (1 sur 4 étudiants)
        mvc.perform(get("/responsable/tableau-de-bord").with(en("helene.rousseau")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("25,0 %")));
    }

    @Test
    void formulaireDOffreInvalideReafficheLesErreurs() throws Exception {
        mvc.perform(post("/tuteur/offres").with(en("julien.mercier")).with(csrf())
                        .param("titre", "")
                        .param("description", "d")
                        .param("dureeSemaines", "0")
                        .param("lieu", "Lyon")
                        .param("nombrePostes", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("tuteur/offre-formulaire"))
                .andExpect(model().attributeHasFieldErrors("offreForm", "titre", "dureeSemaines", "filiereId"))
                .andExpect(content().string(containsString("Le titre est obligatoire.")));
    }

    @Test
    void lesPagesPrincipalesSAffichent() throws Exception {
        Offre publiee = derniereOffreDe("Développeur Java / Spring Boot");
        Utilisateur alice = utilisateurRepository.findByIdentifiant("alice.martin").orElseThrow();
        Candidature c = candidatureRepository.findByOffreAndEtudiant(publiee, alice).orElseThrow();

        mvc.perform(get("/etudiant/offres").with(en("alice.martin"))).andExpect(status().isOk());
        mvc.perform(get("/etudiant/offres/" + publiee.getId()).with(en("alice.martin"))).andExpect(status().isOk());
        mvc.perform(get("/etudiant/candidatures").with(en("alice.martin"))).andExpect(status().isOk());
        mvc.perform(get("/etudiant/candidatures/" + c.getId()).with(en("alice.martin")))
                .andExpect(content().string(containsString("Historique des statuts")));
        mvc.perform(get("/tuteur/offres").with(en("julien.mercier"))).andExpect(status().isOk());
        mvc.perform(get("/tuteur/offres/nouvelle").with(en("julien.mercier"))).andExpect(status().isOk());
        mvc.perform(get("/tuteur/candidatures/" + c.getId()).with(en("julien.mercier")))
                .andExpect(content().string(containsString("Passer en étude")));
        mvc.perform(get("/responsable/offres").with(en("helene.rousseau"))).andExpect(status().isOk());
        mvc.perform(get("/responsable/offres").param("statut", "SOUMISE").with(en("helene.rousseau")))
                .andExpect(content().string(containsString("Assistant DevOps")));
        mvc.perform(get("/responsable/offres/" + derniereOffreDe("Assistant DevOps").getId())
                .with(en("helene.rousseau"))).andExpect(content().string(containsString("Publier l'offre")));
    }
}
