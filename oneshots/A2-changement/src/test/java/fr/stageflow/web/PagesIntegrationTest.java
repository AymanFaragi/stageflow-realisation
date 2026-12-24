package fr.stageflow.web;

import fr.stageflow.DonneesTest;
import fr.stageflow.domain.Offre;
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

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Pages et formulaires de chaque rôle (contrôleurs, validation, vues Thymeleaf).
 */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PagesIntegrationTest {

    private static final String OFFRE_JAVA = "Développeur Java / Spring";
    private static final String OFFRE_DATA = "Analyste de données junior";
    private static final String SUCCES = "succes";
    private static final String ERREUR = "erreur";
    private static final String OFFRE_EXPIREE = "Intégrateur web accessible";
    private static final DateTimeFormatter JJ_MM_AAAA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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
    @Autowired
    private Clock horloge;

    private RequestPostProcessor en(String identifiant) {
        return user(comptes.loadUserByUsername(identifiant));
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }

    @Test
    void lEtudiantRechercheParMotCleEtParLieu() throws Exception {
        mvc.perform(get("/etudiant/offres").with(en("etu.alice")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(OFFRE_JAVA)))
                .andExpect(content().string(containsString(OFFRE_DATA)))
                .andExpect(content().string(not(containsString("Assistant comptable"))))
                .andExpect(content().string(not(containsString("Application mobile"))));
        mvc.perform(get("/etudiant/offres").param("motCle", "spring").with(en("etu.alice")))
                .andExpect(content().string(containsString(OFFRE_JAVA)))
                .andExpect(content().string(not(containsString(OFFRE_DATA))));
        mvc.perform(get("/etudiant/offres").param("lieu", "paris").with(en("etu.alice")))
                .andExpect(content().string(containsString(OFFRE_DATA)))
                .andExpect(content().string(not(containsString(OFFRE_JAVA))));
        mvc.perform(get("/etudiant/offres").param("motCle", "java").param("lieu", "paris").with(en("etu.alice")))
                .andExpect(content().string(containsString("0 offre(s)")));
    }

    @Test
    void candidatureDepuisLaPageOffre() throws Exception {
        Long data = donnees.offre(OFFRE_DATA).getId();
        mvc.perform(get("/etudiant/offres/" + data).with(en("etu.bruno")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Envoyer ma candidature")));
        mvc.perform(post("/etudiant/offres/" + data + "/candidater").with(en("etu.bruno")).with(csrf())
                        .param("lettreMotivation", ""))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("candidatureForm", "lettreMotivation"));
        mvc.perform(post("/etudiant/offres/" + data + "/candidater").with(en("etu.bruno")).with(csrf())
                        .param("lettreMotivation", "Très motivé"))
                .andExpect(redirectedUrlPattern("/etudiant/candidatures/*"))
                .andExpect(flash().attribute(SUCCES, "Candidature envoyée."));
        mvc.perform(get("/etudiant/offres/" + data).with(en("etu.bruno")))
                .andExpect(content().string(containsString("Vous avez déjà candidaté à cette offre")));
    }

    @Test
    void lesReglesMetierSontAfficheesSurLeFormulaireDeCandidature() throws Exception {
        // Chloé a déjà accepté un stage : la règle métier refuse une nouvelle candidature
        Long data = donnees.offre(OFFRE_DATA).getId();
        mvc.perform(post("/etudiant/offres/" + data + "/candidater").with(en("etu.chloe")).with(csrf())
                        .param("lettreMotivation", "Encore"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vous avez déjà accepté un stage.")));
    }

    @Test
    void retraitEtAcceptationParLEtudiant() throws Exception {
        Long aliceJava = donnees.candidature("etu.alice", OFFRE_JAVA).getId();
        mvc.perform(get("/etudiant/candidatures").with(en("etu.alice"))).andExpect(status().isOk())
                .andExpect(content().string(containsString(OFFRE_JAVA)));
        mvc.perform(get("/etudiant/candidatures/" + aliceJava).with(en("etu.alice")))
                .andExpect(content().string(containsString("Retirer ma candidature")))
                .andExpect(content().string(containsString("Historique des statuts")));
        mvc.perform(post("/etudiant/candidatures/" + aliceJava + "/retirer").with(en("etu.alice")).with(csrf()))
                .andExpect(redirectedUrl("/etudiant/candidatures/" + aliceJava))
                .andExpect(flash().attributeExists(SUCCES));
        mvc.perform(post("/etudiant/candidatures/" + aliceJava + "/accepter").with(en("etu.alice")).with(csrf()))
                .andExpect(flash().attribute(ERREUR, "Seule une candidature retenue peut être acceptée."));

        Long brunoJava = donnees.candidature("etu.bruno", OFFRE_JAVA).getId();
        mvc.perform(get("/etudiant/candidatures/" + brunoJava).with(en("etu.bruno")))
                .andExpect(content().string(containsString("Accepter ce stage")));
        mvc.perform(post("/etudiant/candidatures/" + brunoJava + "/accepter").with(en("etu.bruno")).with(csrf()))
                .andExpect(flash().attributeExists(SUCCES));
        assertThat(candidatures.findById(brunoJava).orElseThrow().getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
    }

    @Test
    void leTuteurCreeModifieEtSoumetUneOffre() throws Exception {
        mvc.perform(get("/tuteur/offres").with(en("tuteur.nebula"))).andExpect(status().isOk())
                .andExpect(content().string(containsString(OFFRE_JAVA)))
                .andExpect(content().string(not(containsString(OFFRE_DATA))));
        mvc.perform(get("/tuteur/offres/nouvelle").with(en("tuteur.nebula"))).andExpect(status().isOk());
        mvc.perform(post("/tuteur/offres").with(en("tuteur.nebula")).with(csrf()).param("titre", ""))
                .andExpect(status().isOk()).andExpect(view().name("tuteur/offre-form"))
                .andExpect(model().attributeHasFieldErrors("offreForm", "titre", "description", "lieu"));
        String filiere = donnees.utilisateur("resp.info").getFiliere().getId().toString();
        mvc.perform(post("/tuteur/offres").with(en("tuteur.nebula")).with(csrf())
                        .param("titre", "Testeur logiciel").param("description", "Tests automatisés")
                        .param("filiereId", "999").param("dureeSemaines", "10")
                        .param("lieu", "Grenoble").param("nombrePostes", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("La filière ciblée est inconnue.")));
        mvc.perform(post("/tuteur/offres").with(en("tuteur.nebula")).with(csrf())
                        .param("titre", "Testeur logiciel").param("description", "Tests automatisés")
                        .param("filiereId", filiere).param("dureeSemaines", "10")
                        .param("lieu", "Grenoble").param("nombrePostes", "1"))
                .andExpect(redirectedUrlPattern("/tuteur/offres/*"));
        Offre creee = offres.findAll().stream().max(Comparator.comparing(Offre::getId)).orElseThrow();
        assertThat(creee.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        String url = "/tuteur/offres/" + creee.getId();

        mvc.perform(get(url + "/modifier").with(en("tuteur.nebula")))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Testeur logiciel")));
        mvc.perform(post(url + "/modifier").with(en("tuteur.nebula")).with(csrf()).param("titre", ""))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("offreForm", "titre"));
        mvc.perform(post(url + "/modifier").with(en("tuteur.nebula")).with(csrf())
                        .param("titre", "Testeur logiciel confirmé").param("description", "Tests")
                        .param("filiereId", filiere).param("dureeSemaines", "12")
                        .param("lieu", "Grenoble").param("nombrePostes", "2"))
                .andExpect(redirectedUrl(url));
        // sans date limite, l'offre ne peut pas être soumise
        mvc.perform(post(url + "/soumettre").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(flash().attribute(ERREUR,
                        "La date limite de candidature est obligatoire pour soumettre l'offre."));
        // date limite déjà passée : refusée à la soumission
        String hier = aujourdhui().minusDays(1).toString();
        mvc.perform(post(url + "/modifier").with(en("tuteur.nebula")).with(csrf())
                        .param("titre", "Testeur logiciel confirmé").param("description", "Tests")
                        .param("filiereId", filiere).param("dureeSemaines", "12")
                        .param("lieu", "Grenoble").param("nombrePostes", "2").param("dateLimite", hier))
                .andExpect(redirectedUrl(url));
        mvc.perform(post(url + "/soumettre").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(flash().attribute(ERREUR, containsString("déjà passée")));
        // date invalide : erreur de saisie sur le champ
        mvc.perform(post(url + "/modifier").with(en("tuteur.nebula")).with(csrf())
                        .param("titre", "Testeur logiciel confirmé").param("description", "Tests")
                        .param("filiereId", filiere).param("dureeSemaines", "12")
                        .param("lieu", "Grenoble").param("nombrePostes", "2").param("dateLimite", "pas-une-date"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("offreForm", "dateLimite"))
                .andExpect(content().string(containsString("La date limite de candidature doit être une date valide")));
        LocalDate limite = aujourdhui().plusDays(20);
        mvc.perform(post(url + "/modifier").with(en("tuteur.nebula")).with(csrf())
                        .param("titre", "Testeur logiciel confirmé").param("description", "Tests")
                        .param("filiereId", filiere).param("dureeSemaines", "12")
                        .param("lieu", "Grenoble").param("nombrePostes", "2").param("dateLimite", limite.toString()))
                .andExpect(redirectedUrl(url));
        mvc.perform(get(url + "/modifier").with(en("tuteur.nebula")))
                .andExpect(content().string(containsString("value=\"" + limite + "\"")));
        mvc.perform(post(url + "/soumettre").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(flash().attributeExists(SUCCES));
        assertThat(offres.findById(creee.getId()).orElseThrow().getDateLimite()).isEqualTo(limite);
        mvc.perform(get(url).with(en("tuteur.nebula")))
                .andExpect(content().string(containsString(limite.format(JJ_MM_AAAA))));
        assertThat(offres.findById(creee.getId()).orElseThrow().getStatut()).isEqualTo(StatutOffre.SOUMISE);
        mvc.perform(post(url + "/modifier").with(en("tuteur.nebula")).with(csrf())
                        .param("titre", "X").param("description", "Y").param("filiereId", filiere)
                        .param("dureeSemaines", "12").param("lieu", "G").param("nombrePostes", "2"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Seule une offre en brouillon peut être modifiée.")));
    }

    @Test
    void leTuteurTraiteUneCandidature() throws Exception {
        Long aliceJava = donnees.candidature("etu.alice", OFFRE_JAVA).getId();
        Long java = donnees.offre(OFFRE_JAVA).getId();
        mvc.perform(get("/tuteur/offres/" + java).with(en("tuteur.nebula")))
                .andExpect(content().string(containsString("Alice Martin")));
        mvc.perform(get("/tuteur/candidatures/" + aliceJava).with(en("tuteur.nebula")))
                .andExpect(content().string(containsString("Passer en étude")));
        mvc.perform(post("/tuteur/candidatures/" + aliceJava + "/retenir").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(flash().attributeExists(ERREUR));
        mvc.perform(post("/tuteur/candidatures/" + aliceJava + "/en-etude").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(flash().attributeExists(SUCCES));
        mvc.perform(post("/tuteur/candidatures/" + aliceJava + "/refuser").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(flash().attributeExists(SUCCES));
        assertThat(candidatures.findById(aliceJava).orElseThrow().getStatut()).isEqualTo(StatutCandidature.REFUSEE);
    }

    @Test
    void leResponsablePublieOuRefuseAvecMotif() throws Exception {
        Long linux = donnees.offre("Administrateur systèmes Linux").getId();
        mvc.perform(get("/responsable/offres").with(en("resp.info"))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Administrateur systèmes Linux")))
                .andExpect(content().string(not(containsString("Assistant comptable"))));
        mvc.perform(get("/responsable/offres/" + linux).with(en("resp.info")))
                .andExpect(content().string(containsString("Publier l'offre")));
        mvc.perform(post("/responsable/offres/" + linux + "/refuser").with(en("resp.info")).with(csrf())
                        .param("motif", " "))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("refusForm", "motif"));
        mvc.perform(post("/responsable/offres/" + linux + "/refuser").with(en("resp.info")).with(csrf())
                        .param("motif", "Préciser la durée"))
                .andExpect(redirectedUrl("/responsable/offres/" + linux));
        assertThat(offres.findById(linux).orElseThrow().getStatut()).isEqualTo(StatutOffre.BROUILLON);
        mvc.perform(post("/responsable/offres/" + linux + "/publier").with(en("resp.info")).with(csrf()))
                .andExpect(flash().attributeExists(ERREUR));

        Long controle = donnees.offre("Assistant contrôle de gestion").getId();
        mvc.perform(post("/responsable/offres/" + controle + "/publier").with(en("resp.gea")).with(csrf()))
                .andExpect(flash().attribute(SUCCES, "Offre publiée."));
        assertThat(offres.findById(controle).orElseThrow().getStatut()).isEqualTo(StatutOffre.PUBLIEE);
    }

    @Test
    void tableauDeBordDuResponsable() throws Exception {
        mvc.perform(get("/responsable/tableau-de-bord").with(en("resp.info")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Taux de placement")))
                .andExpect(content().string(containsString("25,0 %")));
    }

    @Test
    void laDateLimiteEstAfficheeALEtudiant() throws Exception {
        Offre java = donnees.offre(OFFRE_JAVA);
        String limite = java.getDateLimite().format(JJ_MM_AAAA);
        mvc.perform(get("/etudiant/offres").with(en("etu.dylan")))
                .andExpect(content().string(containsString("Candidature jusqu'au")))
                .andExpect(content().string(containsString(limite)));
        mvc.perform(get("/etudiant/offres/" + java.getId()).with(en("etu.dylan")))
                .andExpect(content().string(containsString("Date limite de candidature")))
                .andExpect(content().string(containsString("Vous pouvez candidater jusqu'au")))
                .andExpect(content().string(containsString(limite)));
    }

    @Test
    void uneOffreDontLaDateLimiteEstPasseeDisparaitPourLEtudiant() throws Exception {
        Long expiree = donnees.offre(OFFRE_EXPIREE).getId();
        mvc.perform(get("/etudiant/offres").with(en("etu.alice")))
                .andExpect(content().string(not(containsString(OFFRE_EXPIREE))))
                .andExpect(content().string(containsString("2 offre(s)")));
        mvc.perform(get("/etudiant/offres").param("lieu", "marseille").with(en("etu.alice")))
                .andExpect(content().string(containsString("0 offre(s)")));
        mvc.perform(get("/etudiant/offres/" + expiree).with(en("etu.dylan"))).andExpect(status().isForbidden());
        mvc.perform(post("/etudiant/offres/" + expiree + "/candidater").with(en("etu.dylan")).with(csrf())
                        .param("lettreMotivation", "Trop tard ?"))
                .andExpect(redirectedUrl("/etudiant/offres"))
                .andExpect(flash().attribute(ERREUR, containsString("date limite")));
        assertThat(candidatures.findAll()).noneMatch(c -> c.getOffre().getId().equals(expiree)
                && c.getEtudiant().getIdentifiant().equals("etu.dylan"));
    }

    @Test
    void lesCandidaturesDejaDeposeesSurUneOffreExpireeRestentTraitees() throws Exception {
        Long aliceExpiree = donnees.candidature("etu.alice", OFFRE_EXPIREE).getId();
        mvc.perform(get("/etudiant/candidatures").with(en("etu.alice")))
                .andExpect(content().string(containsString(OFFRE_EXPIREE)));
        mvc.perform(get("/etudiant/candidatures/" + aliceExpiree).with(en("etu.alice")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("(dépassée)")))
                .andExpect(content().string(containsString("Retirer ma candidature")));
        mvc.perform(post("/tuteur/candidatures/" + aliceExpiree + "/en-etude").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(flash().attributeExists(SUCCES));
        mvc.perform(post("/tuteur/candidatures/" + aliceExpiree + "/retenir").with(en("tuteur.nebula")).with(csrf()))
                .andExpect(flash().attributeExists(SUCCES));
        assertThat(candidatures.findById(aliceExpiree).orElseThrow().getStatut()).isEqualTo(StatutCandidature.RETENUE);
    }

    @Test
    void leTuteurEtLeResponsableVoientLOffreExpireeAvecSaDateLimite() throws Exception {
        Offre expiree = donnees.offre(OFFRE_EXPIREE);
        String limite = expiree.getDateLimite().format(JJ_MM_AAAA);
        mvc.perform(get("/tuteur/offres").with(en("tuteur.nebula")))
                .andExpect(content().string(containsString(OFFRE_EXPIREE)))
                .andExpect(content().string(containsString("Date limite")))
                .andExpect(content().string(containsString(limite)))
                .andExpect(content().string(containsString("(dépassée)")));
        mvc.perform(get("/tuteur/offres/" + expiree.getId()).with(en("tuteur.nebula")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(limite)))
                .andExpect(content().string(containsString("Alice Martin")));
        mvc.perform(get("/responsable/offres").with(en("resp.info")))
                .andExpect(content().string(containsString(OFFRE_EXPIREE)))
                .andExpect(content().string(containsString(limite)));
        mvc.perform(get("/responsable/offres/" + expiree.getId()).with(en("resp.info")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Date limite de candidature")))
                .andExpect(content().string(containsString("(dépassée)")));
    }
}
