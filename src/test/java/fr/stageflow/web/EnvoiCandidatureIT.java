package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.REFUSEE;
import static fr.stageflow.domaine.StatutCandidature.RETIREE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.domaine.StatutCandidature;
import fr.stageflow.domaine.StatutOffre;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;

class EnvoiCandidatureIT extends SocleCandidature {

    private static final String BOUTON = "Envoyer ma candidature";
    private static final String DEJA = "déjà candidaté";
    private static final String CINQ_ACTIVES = "5 candidatures actives";

    private MockHttpSession lina;

    @BeforeEach
    void connecterLina() throws Exception {
        lina = connecter("lina.morel");
    }

    @Test
    @DisplayName("CA-04.1 – T-04.7 : avec 4 actives et une refusée, Lina envoie une lettre de 5 000 caractères")
    void envoieUneCandidature() throws Exception {
        donnees.candidaturesActives("lina.morel", 4);
        donnees.candidature("lina.morel", offrePubliee("Offre refusée"), REFUSEE);
        Long offre = offrePubliee("Développeur Java");
        // Le navigateur envoie deux caractères par retour à la ligne ; un seul compte.
        String attendue = "a\n".repeat(2499) + "fi";
        assertThat(attendue).hasSize(5000);

        String adresse = candidater(offre, attendue.replace("\n", "\r\n"), lina)
                .andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();

        Map<String, Object> ligne = jdbc.queryForMap("""
                SELECT c.id, c.lettre, c.statut, h.ancien_statut, h.nouveau_statut, a.identifiant
                FROM candidature c JOIN changement_candidature h ON h.candidature_id = c.id
                     JOIN utilisateur a ON a.id = h.auteur_id WHERE c.offre_id = ?""", offre);
        assertThat(adresse).isEqualTo(CANDIDATURES + "/" + ligne.get("id"));
        assertThat(ligne).containsEntry("lettre", attendue).containsEntry("statut", "SOUMISE")
                .containsEntry("ancien_statut", null).containsEntry("nouveau_statut", "SOUMISE")
                .containsEntry("identifiant", "lina.morel");
        lire(adresse, lina).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("Candidature envoyée"), containsString("Développeur Java"),
                containsString("Lina Morel"), containsString(heureDeParisDeLEnvoi(ligne.get("id"))),
                containsString("aucun"), containsString("Soumise"))));
        lire(CANDIDATURES, lina).andExpect(content().string(allOf(
                containsString("href=\"" + adresse + "\""), containsString("Offre refusée"),
                containsString("5 candidatures actives sur 5"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  \r\n ", "\u2003"})
    @DisplayName("CA-04.2 – T-04.8 : une lettre vide ou blanche donne un message sur le champ")
    void refuseUneLettreVide(String lettre) throws Exception {
        Long offre = offrePubliee("Développeur Java");

        candidater(offre, lettre, lina).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("Saisissez une lettre de motivation."), containsString("id=\"lettre-erreur\""),
                containsString(BOUTON))));
        assertThat(etatDesCandidatures()).isEqualTo("[][]");
    }

    @Test
    @DisplayName("CA-04.2 – T-04.8 : une lettre de 5 001 caractères donne un message et reste affichée")
    void refuseUneLettreTropLongue() throws Exception {
        Long offre = offrePubliee("Développeur Java");
        String lettre = "l".repeat(5001);

        candidater(offre, lettre, lina).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("La lettre doit contenir 5000 caractères au plus."), containsString(lettre))));
        assertThat(etatDesCandidatures()).isEqualTo("[][]");
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "RETIREE", "REFUSEE"})
    @DisplayName("CA-04.2 – T-04.9 : Lina ne recandidate pas, même après un retrait ou un refus")
    void refuseUneSecondeCandidature(StatutCandidature statut) throws Exception {
        Long offre = offrePubliee("Développeur Java");
        donnees.candidature("lina.morel", offre, statut);

        verifierLeRefus(offre, DEJA);
    }

    @Test
    @DisplayName("CA-04.2 – T-04.9 : une sixième candidature active est refusée avec un message")
    void refuseLaSixiemeActive() throws Exception {
        donnees.candidaturesActives("lina.morel", 5);

        verifierLeRefus(offrePubliee("Développeur Java"), CINQ_ACTIVES);
    }

    @Test
    @DisplayName("CA-04.2 – T-04.9 : candidater à une offre qui vient d'être pourvue donne un message (D-26)")
    void refuseUneOffrePourvue() throws Exception {
        verifierLeRefus(donnees.offreInformatique("Support technique", "Aide", "Orléans", StatutOffre.POURVUE),
                "pourvue");
    }

    @Test
    @DisplayName("CA-04.1 – T-04.16 : la page d'une offre ouverte propose le formulaire")
    void proposeLeFormulaire() throws Exception {
        donnees.candidaturesActives("lina.morel", 4);
        donnees.candidature("lina.morel", offrePubliee("Offre retirée"), RETIREE);
        Long offre = offrePubliee("Développeur Java");

        lire(offre(offre), lina).andExpect(content().string(allOf(containsString(BOUTON),
                containsString("action=\"" + envoi(offre) + "\""), containsString("for=\"lettre\""))));
    }

    @Test
    @DisplayName("CA-04.2 – T-04.16 : la page explique pourquoi Lina ne peut pas candidater")
    void expliqueLImpossibilite() throws Exception {
        Long dejaVue = offrePubliee("Développeur Java");
        Long candidature = donnees.candidature("lina.morel", dejaVue, SOUMISE);
        donnees.candidaturesActives("lina.morel", 4);

        lire(offre(dejaVue), lina).andExpect(content().string(allOf(containsString(DEJA),
                containsString("href=\"" + CANDIDATURES + "/" + candidature + "\""), not(containsString(BOUTON)))));
        lire(offre(offrePubliee("Testeur logiciel")), lina).andExpect(content().string(allOf(
                containsString(CINQ_ACTIVES), not(containsString(BOUTON)))));
    }

    @Test
    @DisplayName("CA-04.2 – T-04.16 : une offre pourvue est lisible seulement par qui y a candidaté (D-13)")
    void litUneOffrePourvue() throws Exception {
        Long offre = donnees.offreInformatique("Support technique", "Aide", "Orléans", StatutOffre.POURVUE);
        donnees.candidature("lina.morel", offre, REFUSEE);

        lire(offre(offre), lina).andExpect(status().isOk()).andExpect(content().string(allOf(
                containsString("Support technique"), containsString(DEJA), not(containsString(BOUTON)))));
        lire(offre(offre), connecter("hugo.bernard")).andExpect(status().isForbidden());
        lire("/offres", lina).andExpect(content().string(not(containsString("Support technique"))));
    }

    @Test
    @DisplayName("CA-04.1 – T-04.17 : la lettre est affichée échappée")
    void echappeLaLettre() throws Exception {
        String adresse = candidater(offrePubliee("Développeur Java"), "<script>alert(1)</script>", lina)
                .andReturn().getResponse().getRedirectedUrl();

        lire(adresse, lina).andExpect(content().string(allOf(
                containsString("&lt;script&gt;alert(1)&lt;/script&gt;"), not(containsString("<script>")))));
    }

    @Test
    @DisplayName("CA-04.1 – T-04.17 : sans candidature, la liste l'explique ; elle est accessible depuis les offres")
    void expliqueUneListeVide() throws Exception {
        lire(CANDIDATURES, lina).andExpect(status().isOk()).andExpect(content().string(
                containsString("Vous n’avez encore envoyé aucune candidature.")));
        lire("/offres", lina).andExpect(content().string(containsString("href=\"" + CANDIDATURES + "\"")));
    }

    /** Avec une lettre valide ou non, la règle est expliquée sur une page lisible et rien ne change en base. */
    private void verifierLeRefus(Long offre, String explication) throws Exception {
        String avant = etatDesCandidatures();

        for (String lettre : new String[] {LETTRE, ""}) {
            candidater(offre, lettre, lina).andExpect(redirectedUrl("/offres"));
            lire("/offres", lina).andExpect(content().string(containsString(explication)));
        }
        assertThat(etatDesCandidatures()).isEqualTo(avant);
    }

    private String heureDeParisDeLEnvoi(Object candidature) {
        Instant date = jdbc.queryForObject("SELECT date_heure FROM changement_candidature WHERE candidature_id = ?",
                OffsetDateTime.class, candidature).toInstant();
        assertThat(date).isBetween(Instant.now().minusSeconds(60), Instant.now());
        return date.atZone(ZoneId.of("Europe/Paris")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}
