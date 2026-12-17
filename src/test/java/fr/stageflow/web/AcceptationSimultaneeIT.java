package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.RETENUE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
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

/** Les acceptations partent d'autres fils d'exécution, pendant que le test tient le verrou de l'offre. */
class AcceptationSimultaneeIT extends SocleAcceptation {

    private static final long ATTENTE_COURTE_MS = 150;

    private final ExecutorService fils = Executors.newFixedThreadPool(2);

    @Autowired
    private PlatformTransactionManager transactions;

    @AfterEach
    void arreterLesFils() {
        fils.shutdownNow();
    }

    @Test
    @DisplayName("CA-06.3 – T-06.14 : Lina et Inès acceptent le dernier poste au même instant : une seule réussit "
            + "(D-16)")
    void attribueUnSeulPoste() throws Exception {
        Long offre = offreAUnPoste("Développeur Java");
        Long deLina = candidatureDans("lina.morel", offre, RETENUE);
        Long deInes = candidatureDans("ines.caron", offre, RETENUE);
        Long autreDeLina = candidatureDans("lina.morel", offrePubliee("Testeur logiciel"), SOUMISE);
        Long autreDeInes = candidatureDans("ines.caron", offrePubliee("Intégrateur web"), SOUMISE);
        MockHttpSession lina = connecter("lina.morel");
        MockHttpSession ines = connecter("ines.caron");

        List<Future<ResultActions>> reponses = new TransactionTemplate(transactions).execute(etat -> {
            jdbc.queryForList("SELECT id FROM offre WHERE id = ? FOR UPDATE", offre);
            List<Future<ResultActions>> envois = List.of(fils.submit(() -> accepter(deLina, lina)),
                    fils.submit(() -> accepter(deInes, ines)));
            for (Future<ResultActions> envoi : envois) {
                assertThatThrownBy(() -> envoi.get(ATTENTE_COURTE_MS, TimeUnit.MILLISECONDS))
                        .isInstanceOf(TimeoutException.class);
            }
            return envois;
        });

        MvcResult pourLina = reponses.get(0).get(10, TimeUnit.SECONDS)
                .andExpect(redirectedUrl(CANDIDATURES)).andReturn();
        MvcResult pourInes = reponses.get(1).get(10, TimeUnit.SECONDS)
                .andExpect(redirectedUrl(CANDIDATURES)).andReturn();
        boolean linaAGagne = pourLina.getFlashMap().containsKey("confirmation");
        assertThat(pourInes.getFlashMap().containsKey("confirmation")).isNotEqualTo(linaAGagne);
        MvcResult perdante = linaAGagne ? pourInes : pourLina;
        assertThat(perdante.getFlashMap().get("erreur")).asString().contains("pourvue");

        String gagnant = linaAGagne ? "lina.morel" : "ines.caron";
        assertThat(acceptees(offre)).isEqualTo(1);
        assertThat(statutDeLOffre(offre)).isEqualTo("POURVUE");
        assertThat(derniereLigne(linaAGagne ? deInes : deLina)).isEqualTo(gagnant + "|RETENUE|REFUSEE|auto");
        assertThat(statut(linaAGagne ? autreDeLina : autreDeInes)).isEqualTo("RETIREE");
        assertThat(statut(linaAGagne ? autreDeInes : autreDeLina)).isEqualTo("SOUMISE");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM changement_candidature WHERE candidature_id = ?",
                Integer.class, linaAGagne ? autreDeInes : autreDeLina)).isEqualTo(1);
    }
}
