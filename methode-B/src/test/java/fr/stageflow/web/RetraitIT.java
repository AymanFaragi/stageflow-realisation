package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.domaine.StatutCandidature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.mock.web.MockHttpSession;

class RetraitIT extends SocleRetrait {

    private static final String LETTRE_SUIVANTE = "Je souhaite rejoindre votre équipe.";

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "EN_ETUDE"})
    @DisplayName("CA-07.1 – T-07.5 : Lina, avec 5 actives, retire une candidature et peut de nouveau candidater")
    void retireEtLiberUnePlace(StatutCandidature statut) throws Exception {
        donnees.candidaturesActives("lina.morel", 3);
        Long autre = candidatureDans("lina.morel", offrePubliee("Testeur logiciel"),
                statut == SOUMISE ? StatutCandidature.EN_ETUDE : SOUMISE);
        Long retiree = candidatureDans("lina.morel", offrePubliee("Intégrateur web"), statut);
        Long nouvelle = offrePubliee("Développeur Java");
        MockHttpSession lina = connecter("lina.morel");
        candidater(nouvelle, LETTRE_SUIVANTE, lina).andExpect(flash().attribute("erreur",
                containsString("5 candidatures actives")));
        lire(CANDIDATURES + "/" + retiree, lina).andExpect(content().string(containsString(retrait(retiree))));

        retirer(retiree, lina).andExpect(redirectedUrl(CANDIDATURES))
                .andExpect(flash().attribute("confirmation", containsString("retirée")));

        assertThat(derniereLigne(retiree)).isEqualTo("lina.morel|" + statut.name() + "|RETIREE|manuel");
        assertThat(statut(autre)).isNotEqualTo("RETIREE");
        lire(CANDIDATURES, lina).andExpect(content().string(containsString("4 candidatures actives")));
        lire(CANDIDATURES + "/" + retiree, lina).andExpect(content().string(allOf(containsString("Lina Morel"),
                containsString("Retirée"), not(containsString(retrait(retiree))))));

        candidater(nouvelle, LETTRE_SUIVANTE, lina).andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("confirmation", "Candidature envoyée."));
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM candidature c JOIN utilisateur u ON u.id = c.etudiant_id
                WHERE u.identifiant = 'lina.morel' AND c.statut IN ('SOUMISE', 'EN_ETUDE', 'RETENUE')""",
                Integer.class)).isEqualTo(5);
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"RETENUE", "ACCEPTEE", "REFUSEE", "RETIREE"})
    @DisplayName("CA-07.2 – T-07.6 : Lina ne peut retirer une candidature retenue, acceptée, refusée ou retirée")
    void refuseLeRetrait(StatutCandidature statut) throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), statut);
        MockHttpSession lina = connecter("lina.morel");
        lire(CANDIDATURES + "/" + candidature, lina)
                .andExpect(content().string(not(containsString(retrait(candidature)))));
        String avant = etatDesCandidatures();

        retirer(candidature, lina).andExpect(redirectedUrl(CANDIDATURES))
                .andExpect(flash().attribute("erreur", REFUS_RETRAIT));

        assertThat(etatDesCandidatures()).isEqualTo(avant);
        assertThat(statut(candidature)).isEqualTo(statut.name());
    }
}
