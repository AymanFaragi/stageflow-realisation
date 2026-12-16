package fr.stageflow.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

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

    private <T> T enTenantLeVerrou(Long id, Callable<T> action) {
        return new TransactionTemplate(transactions).execute(etat -> {
            jdbc.queryForList("SELECT id FROM offre WHERE id = ? FOR UPDATE", id);
            try {
                return action.call();
            } catch (Exception erreur) {
                throw new IllegalStateException(erreur);
            }
        });
    }
}
