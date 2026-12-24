package fr.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import fr.stageflow.domaine.StatutCandidature;
import fr.stageflow.domaine.StatutOffre;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/** Les requêtes partent d'autres fils d'exécution, pendant que le test tient le verrou de l'offre. */
class SoumissionSimultaneeIT extends SocleEntreprise {

    private static final long ATTENTE_COURTE_MS = 150;

    private final ExecutorService fils = Executors.newFixedThreadPool(2);

    @Autowired
    private PlatformTransactionManager transactions;

    @AfterEach
    void arreterLesFils() {
        fils.shutdownNow();
    }

    @Test
    @DisplayName("CA-02.2 – T-02.16 : deux soumissions simultanées n'en donnent qu'une (D-16)")
    void soumetUneSeuleFois() throws Exception {
        Long id = donnees.brouillonDePaul("Développeur Java");
        MockHttpSession paul = connecter("paul.garnier");
        MockHttpSession nadia = connecter("nadia.leroux");

        List<Future<ResultActions>> reponses = enTenantLeVerrou(id, () -> {
            List<Future<ResultActions>> envois = List.of(
                    fils.submit(() -> soumettre(id, paul)), fils.submit(() -> soumettre(id, nadia)));
            for (Future<ResultActions> envoi : envois) {
                assertThatThrownBy(() -> envoi.get(ATTENTE_COURTE_MS, TimeUnit.MILLISECONDS))
                        .isInstanceOf(TimeoutException.class);
            }
            return envois;
        });

        int reussites = 0;
        for (Future<ResultActions> reponse : reponses) {
            MvcResult resultat = reponse.get(10, TimeUnit.SECONDS).andExpect(redirectedUrl(page(id))).andReturn();
            reussites += resultat.getFlashMap().containsKey("confirmation") ? 1 : 0;
        }
        assertThat(reussites).isEqualTo(1);
        assertThat(nombreDeChangements(id)).isEqualTo(2);
    }

    @Test
    @DisplayName("CA-02.2 – T-02.16 : un verrou tenu trop longtemps donne un message, sans rien changer")
    void abandonneApresUneAttenteTropLongue() throws Exception {
        Long id = donnees.brouillonDePaul("Développeur Java");
        MockHttpSession paul = connecter("paul.garnier");
        String avant = etatDesOffres();

        ResultActions reponse = enTenantLeVerrou(id,
                () -> fils.submit(() -> soumettre(id, paul)).get(30, TimeUnit.SECONDS));

        reponse.andExpect(redirectedUrl("/"));
        lire("/", paul).andExpect(content().string(containsString("Réessayez")));
        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-03.1, CA-03.2 – T-03.16 : publier et refuser en même temps ne donnent qu'une décision (D-16)")
    void decideUneSeuleFois() throws Exception {
        Long id = donnees.offreSoumise("Développeur Java");
        String adresse = "/filiere/offres/" + id;
        MockHttpSession claire = connecter("claire.fontaine");
        MockHttpSession autreSession = connecter("claire.fontaine");
        MultiValueMap<String, String> motif = new LinkedMultiValueMap<>();
        motif.add("motif", "Préciser les missions");

        List<Future<ResultActions>> reponses = enTenantLeVerrou(id, () -> {
            List<Future<ResultActions>> envois = List.of(
                    fils.submit(() -> envoyer(adresse + "/publier", new LinkedMultiValueMap<>(), claire)),
                    fils.submit(() -> envoyer(adresse + "/refuser", motif, autreSession)));
            for (Future<ResultActions> envoi : envois) {
                assertThatThrownBy(() -> envoi.get(ATTENTE_COURTE_MS, TimeUnit.MILLISECONDS))
                        .isInstanceOf(TimeoutException.class);
            }
            return envois;
        });

        boolean publiee = estConfirmee(reponses.get(0));
        boolean refusee = estConfirmee(reponses.get(1));
        assertThat(publiee).isNotEqualTo(refusee);
        assertThat(jdbc.queryForObject("SELECT statut FROM offre WHERE id = ?", String.class, id))
                .isEqualTo(publiee ? "PUBLIEE" : "BROUILLON");
        assertThat(nombreDeChangements(id)).isEqualTo(3);
    }

    @Test
    @DisplayName("CA-04.2 – T-04.13 : la même candidature envoyée deux fois au même instant est enregistrée une fois")
    void candidateUneSeuleFois() throws Exception {
        Long offre = offrePubliee("Développeur Java");

        verifierUnSeulEnvoi(offre, offre, 1, "déjà candidaté");
    }

    @Test
    @DisplayName("CA-04.2 – T-04.14 : avec 4 actives, deux candidatures au même instant n'en ajoutent qu'une")
    void neDepassePasCinqActives() throws Exception {
        donnees.candidaturesActives("lina.morel", 4);

        verifierUnSeulEnvoi(offrePubliee("Développeur Java"), offrePubliee("Testeur logiciel"), 5,
                "5 candidatures actives");
    }

    @Test
    @DisplayName("CA-04.2 – T-04.15 : si le compte reste verrouillé trop longtemps, Lina lit un message sur /offres")
    void abandonneLaCandidature() throws Exception {
        Long offre = offrePubliee("Développeur Java");
        MockHttpSession lina = connecter("lina.morel");

        ResultActions reponse = enTenantLeCompteDeLina(
                () -> fils.submit(() -> candidater(offre, lina)).get(30, TimeUnit.SECONDS));

        verifierLeMessage(reponse, lina, "Réessayez");
        assertThat(nombreDeCandidatures()).isZero();
    }

    @Test
    @DisplayName("CA-04.2 – T-04.15 : un doublon que seule la base détecte donne un message, pas une erreur (I-03)")
    void expliqueLeDoublonRefuseParLaBase() throws Exception {
        Long offre = offrePubliee("Développeur Java");
        MockHttpSession lina = connecter("lina.morel");

        // L'autre candidature n'est pas encore validée : la requête ne la voit pas, mais la base la connaît.
        Future<ResultActions> envoi = new TransactionTemplate(transactions).execute(etat -> {
            donnees.candidature("lina.morel", offre, StatutCandidature.SOUMISE);
            Future<ResultActions> enCours = fils.submit(() -> candidater(offre, lina));
            assertThatThrownBy(() -> enCours.get(ATTENTE_COURTE_MS, TimeUnit.MILLISECONDS))
                    .isInstanceOf(TimeoutException.class);
            return enCours;
        });

        verifierLeMessage(envoi.get(10, TimeUnit.SECONDS), lina, "déjà été enregistrée");
        assertThat(nombreDeCandidatures()).isEqualTo(1);
    }

    /** L'accueil renvoie l'étudiant aux offres, sans perdre le message. */
    private void verifierLeMessage(ResultActions reponse, MockHttpSession lina, String message) throws Exception {
        reponse.andExpect(redirectedUrl("/"));
        lire("/", lina).andExpect(redirectedUrl("/offres"));
        lire("/offres", lina).andExpect(content().string(containsString(message)));
    }

    private void verifierUnSeulEnvoi(Long premiere, Long seconde, int attendues, String explication)
            throws Exception {
        MockHttpSession lina = connecter("lina.morel");
        MockHttpSession autreSession = connecter("lina.morel");

        List<Future<ResultActions>> reponses = enTenantLeCompteDeLina(() -> {
            List<Future<ResultActions>> envois = List.of(fils.submit(() -> candidater(premiere, lina)),
                    fils.submit(() -> candidater(seconde, autreSession)));
            for (Future<ResultActions> envoi : envois) {
                assertThatThrownBy(() -> envoi.get(ATTENTE_COURTE_MS, TimeUnit.MILLISECONDS))
                        .isInstanceOf(TimeoutException.class);
            }
            return envois;
        });

        boolean premiereEnvoyee = estConfirmee(reponses.get(0));
        assertThat(premiereEnvoyee).isNotEqualTo(estConfirmee(reponses.get(1)));
        MvcResult refus = reponses.get(premiereEnvoyee ? 1 : 0).get().andExpect(redirectedUrl("/offres")).andReturn();
        assertThat(refus.getFlashMap().get("erreur")).asString().contains(explication);
        assertThat(nombreDeCandidatures()).isEqualTo(attendues);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM changement_candidature", Integer.class))
                .isEqualTo(attendues);
    }

    private Long offrePubliee(String titre) {
        return donnees.offreInformatique(titre, "Participer à un projet", "Orléans", StatutOffre.PUBLIEE);
    }

    private ResultActions candidater(Long offre, MockHttpSession session) throws Exception {
        MultiValueMap<String, String> champs = new LinkedMultiValueMap<>();
        champs.add("lettre", "Ma motivation");
        return envoyer("/offres/" + offre + "/candidater", champs, session);
    }

    private int nombreDeCandidatures() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM candidature", Integer.class);
    }

    private <T> T enTenantLeCompteDeLina(Callable<T> action) {
        return enTenant("SELECT id FROM utilisateur WHERE identifiant = ? FOR UPDATE", "lina.morel", action);
    }

    private static boolean estConfirmee(Future<ResultActions> reponse) throws Exception {
        return reponse.get(10, TimeUnit.SECONDS).andReturn().getFlashMap().containsKey("confirmation");
    }

    private <T> T enTenantLeVerrou(Long id, Callable<T> action) {
        return enTenant("SELECT id FROM offre WHERE id = ? FOR UPDATE", id, action);
    }

    private <T> T enTenant(String verrou, Object cle, Callable<T> action) {
        return new TransactionTemplate(transactions).execute(etat -> {
            jdbc.queryForList(verrou, cle);
            try {
                return action.call();
            } catch (Exception erreur) {
                throw new IllegalStateException(erreur);
            }
        });
    }
}
