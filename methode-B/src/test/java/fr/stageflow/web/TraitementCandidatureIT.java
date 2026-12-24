package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.ACCEPTEE;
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
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;

class TraitementCandidatureIT extends SocleTraitement {

    @Test
    @DisplayName("CA-05.1 – T-05.6 : Nadia lit sur l'offre de Paul la candidature de Lina, son nom et sa lettre")
    void litLaCandidature() throws Exception {
        Long offre = offrePubliee("Développeur Java");
        Long candidature = candidatureDans("lina.morel", offre, SOUMISE);
        candidatureDans("hugo.bernard", offre, RETENUE);
        MockHttpSession nadia = connecter("nadia.leroux");

        lire(page(offre), nadia).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("Candidatures reçues"), containsString("Lina Morel"), containsString("Hugo Bernard"),
                containsString(RECUES + candidature))));
        lire(RECUES + candidature, nadia).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("Lina Morel"), containsString("Lettre fictive"), containsString("Soumise"),
                containsString("Développeur Java"), containsString(RECUES + candidature + "/etudier"),
                not(containsString(RECUES + candidature + "/retenir")))));
    }

    @ParameterizedTest
    @CsvSource({"SOUMISE, etudier, EN_ETUDE, En étude", "EN_ETUDE, retenir, RETENUE, Retenue",
        "EN_ETUDE, refuser, REFUSEE, Refusée"})
    @DisplayName("CA-05.1 – T-05.7 : Nadia fait avancer la candidature ; Lina voit le statut et l'historique")
    void faitAvancer(StatutCandidature depart, String action, StatutCandidature arrivee, String libelle)
            throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), depart);
        MockHttpSession nadia = connecter("nadia.leroux");

        agir(candidature, action, nadia).andExpect(redirectedUrl(RECUES + candidature))
                .andExpect(flash().attributeExists("confirmation"));

        assertThat(statut(candidature)).isEqualTo(arrivee.name());
        assertThat(jdbc.queryForObject("""
                SELECT u.identifiant || '|' || h.ancien_statut || '|' || h.nouveau_statut
                FROM changement_candidature h JOIN utilisateur u ON u.id = h.auteur_id
                WHERE h.candidature_id = ? ORDER BY h.id DESC LIMIT 1""", String.class, candidature))
                .isEqualTo("nadia.leroux|" + depart + "|" + arrivee);
        String heure = heureDeParisDuDernierChangement(candidature);
        lire(RECUES + candidature, nadia).andExpect(content().string(allOf(containsString(libelle),
                containsString("Nadia Leroux"), containsString(heure))));
        MockHttpSession lina = connecter("lina.morel");
        lire(CANDIDATURES, lina).andExpect(content().string(containsString(libelle)));
        lire(CANDIDATURES + "/" + candidature, lina).andExpect(content().string(allOf(containsString(libelle),
                containsString("Nadia Leroux"), containsString(heure))));
    }

    @Test
    @DisplayName("CA-05.2 – T-05.8 : Paul retient Hugo alors que Lina est déjà retenue sur l'unique poste (D-09)")
    void retientPlusQueLesPostes() throws Exception {
        Long offre = offreAUnPoste("Développeur Java");
        Long deLina = candidatureDans("lina.morel", offre, RETENUE);
        Long deHugo = candidatureDans("hugo.bernard", offre, EN_ETUDE);

        agir(deHugo, "retenir", connecter("paul.garnier")).andExpect(flash().attributeExists("confirmation"));

        assertThat(statut(deLina)).isEqualTo("RETENUE");
        assertThat(statut(deHugo)).isEqualTo("RETENUE");
        assertThat(jdbc.queryForObject("SELECT statut FROM offre WHERE id = ?", String.class, offre))
                .isEqualTo("PUBLIEE");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM candidature WHERE statut = 'ACCEPTEE'", Integer.class))
                .isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"retenir", "refuser"})
    @DisplayName("CA-05.3 – T-05.9 : Paul ne retient ni ne refuse une candidature soumise (D-10)")
    void refuseUneDecisionTropTot(String action) throws Exception {
        verifierLeRefus(candidatureDans("lina.morel", offrePubliee("Développeur Java"), SOUMISE), action,
                "en étude");
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"RETENUE", "ACCEPTEE", "REFUSEE", "RETIREE"})
    @DisplayName("CA-05.3 – T-05.9 : Paul ne change plus le statut d'une candidature décidée")
    void refuseUnChangementTardif(StatutCandidature statut) throws Exception {
        Long candidature = candidatureDans("lina.morel", offrePubliee("Développeur Java"), statut);
        for (String action : ACTIONS) {
            verifierLeRefus(candidature, action, action.equals("etudier") ? "soumise" : "en étude");
        }
    }

    @Test
    @DisplayName("CA-05.1 – T-05.13 : une lettre contenant du HTML est affichée comme du texte")
    void echappeLaLettre() throws Exception {
        Long offre = offrePubliee("Développeur Java");
        candidater(offre, "<script>alert(1)</script>", connecter("lina.morel"));
        Long candidature = jdbc.queryForObject("SELECT id FROM candidature", Long.class);

        lire(RECUES + candidature, connecter("paul.garnier")).andExpect(content().string(allOf(
                containsString("&lt;script&gt;alert(1)&lt;/script&gt;"), not(containsString("<script>")))));
    }

    @Test
    @DisplayName("CA-05.1 – T-05.13 : une offre sans candidature l'indique au tuteur")
    void signaleLAbsenceDeCandidature() throws Exception {
        Long offre = offrePubliee("Développeur Java");
        donnees.candidature("lina.morel", offrePubliee("Testeur logiciel"), ACCEPTEE);

        lire(page(offre), connecter("paul.garnier")).andExpect(content().string(allOf(
                containsString("Aucune candidature reçue pour cette offre."), not(containsString("Lina Morel")))));
    }

    private void verifierLeRefus(Long candidature, String action, String explication) throws Exception {
        MockHttpSession paul = connecter("paul.garnier");
        String avant = etatDesCandidatures();

        agir(candidature, action, paul).andExpect(redirectedUrl(RECUES + candidature))
                .andExpect(flash().attribute("erreur", containsString(explication)));

        assertThat(etatDesCandidatures()).isEqualTo(avant);
        lire(RECUES + candidature, paul).andExpect(status().isOk());
    }

    private String heureDeParisDuDernierChangement(Long candidature) {
        Instant date = jdbc.queryForObject("""
                SELECT date_heure FROM changement_candidature WHERE candidature_id = ?
                ORDER BY id DESC LIMIT 1""", OffsetDateTime.class, candidature).toInstant();
        assertThat(date).isBetween(Instant.now().minusSeconds(60), Instant.now());
        return date.atZone(ZoneId.of("Europe/Paris")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
