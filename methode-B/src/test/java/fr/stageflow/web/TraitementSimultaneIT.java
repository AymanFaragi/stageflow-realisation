package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import java.util.List;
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

/** Les requêtes partent d'autres fils d'exécution, pendant que le test tient le verrou de la candidature. */
class TraitementSimultaneIT extends SocleTraitement {

    private static final long ATTENTE_COURTE_MS = 150;

    private final ExecutorService fils = Executors.newFixedThreadPool(2);

    @Autowired
    private PlatformTransactionManager transactions;

    @AfterEach
    void arreterLesFils() {
        fils.shutdownNow();
    }

    @Test
    @DisplayName("CA-05.3 – T-05.12 : Paul retient et Nadia refuse au même instant : une seule décision (D-16)")
    void decideUneSeuleFois() throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), EN_ETUDE);
        MockHttpSession paul = connecter("paul.garnier");
        MockHttpSession nadia = connecter("nadia.leroux");

        List<Future<ResultActions>> reponses = new TransactionTemplate(transactions).execute(etat -> {
            jdbc.queryForList("SELECT id FROM candidature WHERE id = ? FOR UPDATE", candidature);
            List<Future<ResultActions>> envois = List.of(fils.submit(() -> agir(candidature, "retenir", paul)),
                    fils.submit(() -> agir(candidature, "refuser", nadia)));
            for (Future<ResultActions> envoi : envois) {
                assertThatThrownBy(() -> envoi.get(ATTENTE_COURTE_MS, TimeUnit.MILLISECONDS))
                        .isInstanceOf(TimeoutException.class);
            }
            return envois;
        });

        MvcResult retenue = reponses.get(0).get(10, TimeUnit.SECONDS)
                .andExpect(redirectedUrl(RECUES + candidature)).andReturn();
        MvcResult refusee = reponses.get(1).get(10, TimeUnit.SECONDS)
                .andExpect(redirectedUrl(RECUES + candidature)).andReturn();
        boolean paulAGagne = retenue.getFlashMap().containsKey("confirmation");
        assertThat(refusee.getFlashMap().containsKey("confirmation")).isNotEqualTo(paulAGagne);
        MvcResult perdante = paulAGagne ? refusee : retenue;
        assertThat(perdante.getFlashMap().get("erreur")).asString().contains("en étude");
        assertThat(statut(candidature)).isEqualTo(paulAGagne ? "RETENUE" : "REFUSEE");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM changement_candidature WHERE candidature_id = ?",
                Integer.class, candidature)).isEqualTo(3);
    }
}
