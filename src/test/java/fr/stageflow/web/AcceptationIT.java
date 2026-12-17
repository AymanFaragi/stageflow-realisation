package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutCandidature.RETENUE;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.mock.web.MockHttpSession;

class AcceptationIT extends SocleAcceptation {

    private static final String AUTOMATIQUE_LINA = "Lina Morel (automatique)";
    private static final String AUTOMATIQUE_ANONYME = "un étudiant (automatique)";

    @Test
    @DisplayName("CA-06.1 – T-06.9 : Lina accepte un stage de 2 postes ; ses trois autres candidatures sont retirées")
    void accepteEtRetireLesAutres() throws Exception {
        Long java = offrePubliee("Développeur Java");
        Long acceptee = candidatureDans("lina.morel", java, RETENUE);
        Long soumise = candidatureDans("lina.morel", offrePubliee("Testeur logiciel"), SOUMISE);
        Long enEtude = candidatureDans("lina.morel", offrePubliee("Intégrateur web"), EN_ETUDE);
        Long retenue = candidatureDans("lina.morel", offrePubliee("Développeur web"), RETENUE);
        MockHttpSession lina = connecter("lina.morel");
        lire(CANDIDATURES + "/" + acceptee, lina).andExpect(content().string(containsString(acceptation(acceptee))));

        accepter(acceptee, lina).andExpect(redirectedUrl(CANDIDATURES))
                .andExpect(flash().attribute("confirmation", containsString("Stage accepté")));

        assertThat(derniereLigne(acceptee)).isEqualTo("lina.morel|RETENUE|ACCEPTEE|manuel");
        assertThat(derniereLigne(soumise)).isEqualTo("lina.morel|SOUMISE|RETIREE|auto");
        assertThat(derniereLigne(enEtude)).isEqualTo("lina.morel|EN_ETUDE|RETIREE|auto");
        assertThat(derniereLigne(retenue)).isEqualTo("lina.morel|RETENUE|RETIREE|auto");
        assertThat(statutDeLOffre(java)).isEqualTo("PUBLIEE");
        assertThat(acceptees(java)).isEqualTo(1);
        lire(CANDIDATURES, lina).andExpect(content().string(allOf(containsString("Acceptée"),
                containsString("Retirée"), containsString("0 candidature active"))));
        lire(CANDIDATURES + "/" + retenue, lina).andExpect(content().string(containsString(AUTOMATIQUE_LINA)));
        lire(page(java), connecter("paul.garnier")).andExpect(content().string(allOf(
                containsString("Postes attribués"), containsString("1 sur 2"), containsString("Publiée"))));
    }

    @Test
    @DisplayName("CA-06.2 – T-06.10 : le dernier poste pourvoit l'offre ; Inès et Hugo sont refusés automatiquement")
    void pourvoitLOffre() throws Exception {
        Long offre = offreAUnPoste("Développeur Java");
        Long deLina = candidatureDans("lina.morel", offre, RETENUE);
        Long deInes = candidatureDans("ines.caron", offre, RETENUE);
        Long deHugo = candidatureDans("hugo.bernard", offre, EN_ETUDE);

        accepter(deLina, connecter("lina.morel")).andExpect(flash().attributeExists("confirmation"));

        assertThat(statutDeLOffre(offre)).isEqualTo("POURVUE");
        assertThat(jdbc.queryForObject("""
                SELECT u.identifiant || '|' || h.ancien_statut || '|' || h.nouveau_statut || '|' || h.automatique
                FROM changement_offre h JOIN utilisateur u ON u.id = h.auteur_id
                WHERE h.offre_id = ? ORDER BY h.id DESC LIMIT 1""", String.class, offre))
                .isEqualTo("lina.morel|PUBLIEE|POURVUE|TRUE");
        assertThat(derniereLigne(deInes)).isEqualTo("lina.morel|RETENUE|REFUSEE|auto");
        assertThat(derniereLigne(deHugo)).isEqualTo("lina.morel|EN_ETUDE|REFUSEE|auto");

        MockHttpSession ines = connecter("ines.caron");
        MockHttpSession hugo = connecter("hugo.bernard");
        lire(offre(offre), ines).andExpect(status().isOk());
        lire(offre(offre), hugo).andExpect(status().isOk());
        lire(offre(offre), connecter("noe.lambert")).andExpect(status().isForbidden());

        MockHttpSession paul = connecter("paul.garnier");
        lire(RECUES + deInes, paul).andExpect(content().string(containsString(AUTOMATIQUE_LINA)));
        lire(page(offre), paul).andExpect(content().string(allOf(containsString(AUTOMATIQUE_LINA),
                containsString("1 sur 1"))));
        lire("/filiere/offres/" + offre, connecter("claire.fontaine")).andExpect(status().isOk())
                .andExpect(content().string(allOf(containsString(AUTOMATIQUE_ANONYME), not(containsString("Lina")))));
        lire(CANDIDATURES + "/" + deInes, ines).andExpect(content().string(allOf(
                containsString(AUTOMATIQUE_ANONYME), containsString("Refusée"), not(containsString("Lina")))));
        lire(CANDIDATURES + "/" + deHugo, hugo).andExpect(content().string(allOf(
                containsString(AUTOMATIQUE_ANONYME), not(containsString("Lina")))));
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "EN_ETUDE", "REFUSEE", "RETIREE"})
    @DisplayName("CA-06.3 – T-06.11 : Lina ne peut accepter une candidature qui n'est pas retenue")
    void refuseUneCandidatureNonRetenue(StatutCandidature statut) throws Exception {
        Long offre = offrePubliee("Développeur Java");
        Long candidature = candidatureDans("lina.morel", offre, statut);
        candidatureDans("lina.morel", offrePubliee("Testeur logiciel"), SOUMISE);
        MockHttpSession lina = connecter("lina.morel");
        lire(CANDIDATURES + "/" + candidature, lina).andExpect(status().isOk())
                .andExpect(content().string(not(containsString(acceptation(candidature)))));
        String avant = etatDesCandidatures() + etatDesOffres();

        accepter(candidature, lina).andExpect(redirectedUrl(CANDIDATURES))
                .andExpect(flash().attribute("erreur", containsString("retenue")));

        assertThat(etatDesCandidatures() + etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-06.3 – T-06.12 : Lina, qui a accepté un stage, ne peut plus candidater (D-06)")
    void empecheDeCandidaterApresUnStage() throws Exception {
        Long acceptee = candidatureDans("lina.morel", offrePubliee("Développeur Java"), RETENUE);
        Long autre = offrePubliee("Testeur logiciel");
        MockHttpSession lina = connecter("lina.morel");
        accepter(acceptee, lina).andExpect(flash().attributeExists("confirmation"));
        String avant = etatDesCandidatures();

        lire(offre(autre), lina).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("déjà accepté un stage"), not(containsString(envoi(autre))))));
        candidater(autre, LETTRE, lina).andExpect(flash().attribute("erreur", containsString("déjà accepté")));

        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }
}
