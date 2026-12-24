package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import fr.stageflow.application.CandidatureEntrepriseService;
import fr.stageflow.application.CompteService;
import fr.stageflow.application.UtilisateurConnecte;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Paul retient la candidature dans la transaction du test, qui garde ainsi le verrou ; le retrait de Lina part d'un
 * autre fil d'exécution pendant ce temps.
 */
class RetraitSimultaneIT extends SocleRetrait {

    private static final long ATTENTE_COURTE_MS = 150;

    private final ExecutorService fil = Executors.newSingleThreadExecutor();

    @Autowired
    private PlatformTransactionManager transactions;

    @Autowired
    private CompteService comptes;

    @Autowired
    private CandidatureEntrepriseService traitement;

    @AfterEach
    void arreter() {
        fil.shutdownNow();
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("CA-07.2 – T-07.8 : Paul retient au même instant et passe le premier : Lina reçoit un message (D-16)")
    void retenueAvantLeRetrait() throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), EN_ETUDE);
        MockHttpSession lina = connecter("lina.morel");
        UtilisateurConnecte paul = (UtilisateurConnecte) comptes.loadUserByUsername("paul.garnier");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(paul, null, paul.getAuthorities()));

        Future<ResultActions> retrait = new TransactionTemplate(transactions).execute(etat -> {
            traitement.retenir(candidature, paul);
            Future<ResultActions> envoi = fil.submit(() -> retirer(candidature, lina));
            assertThatThrownBy(() -> envoi.get(ATTENTE_COURTE_MS, TimeUnit.MILLISECONDS))
                    .isInstanceOf(TimeoutException.class);
            return envoi;
        });

        retrait.get(10, TimeUnit.SECONDS).andExpect(redirectedUrl(CANDIDATURES))
                .andExpect(flash().attribute("erreur", REFUS_RETRAIT));
        assertThat(statut(candidature)).isEqualTo("RETENUE");
        assertThat(lignesDHistorique(candidature)).isEqualTo(3);
    }
}
