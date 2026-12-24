package fr.stageflow.web;

import static fr.stageflow.domaine.StatutOffre.BROUILLON;
import static fr.stageflow.domaine.StatutOffre.POURVUE;
import static fr.stageflow.domaine.StatutOffre.PUBLIEE;
import static fr.stageflow.domaine.StatutOffre.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.domaine.StatutOffre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.util.LinkedMultiValueMap;

class DecisionOffreIT extends SocleFiliere {

    private static final String TITRE = "Développeur Java";

    @Test
    @DisplayName("CA-03.1 – T-03.6 : Claire publie, Lina trouve l'offre et l'historique l'indique")
    void publie() throws Exception {
        Long id = donnees.offreSoumise(TITRE);
        MockHttpSession claire = connecter("claire.fontaine");
        MockHttpSession lina = connecter("lina.morel");
        lire("/offres", lina).andExpect(content().string(not(containsString(TITRE))));

        publier(id, claire).andExpect(redirectedUrl(decision(id)))
                .andExpect(flash().attributeExists("confirmation"));

        assertThat(statut(id)).isEqualTo("PUBLIEE");
        lire("/offres", lina).andExpect(content().string(containsString(TITRE)));
        jdbc.update("UPDATE changement_offre SET date_heure = TIMESTAMP WITH TIME ZONE '2026-07-01 10:00:00+00:00' "
                + "WHERE offre_id = ? AND nouveau_statut = 'PUBLIEE'", id);
        String[] ligne = {"01/07/2026 12:00", "Claire Fontaine", "Soumise", "Publiée"};
        lire(decision(id), claire).andExpect(content().string(stringContainsInOrder(ligne)));
        lire(page(id), connecter("paul.garnier")).andExpect(content().string(stringContainsInOrder(ligne)));
    }

    @Test
    @DisplayName("CA-03.2 – T-03.7 : Claire refuse, Paul et Nadia lisent le motif et modifient l'offre")
    void refuse() throws Exception {
        Long id = donnees.offreSoumise(TITRE);
        MockHttpSession claire = connecter("claire.fontaine");

        refuser(id, MOTIF, claire).andExpect(redirectedUrl(OFFRES_FILIERE))
                .andExpect(flash().attributeExists("confirmation"));

        assertThat(statut(id)).isEqualTo("BROUILLON");
        lire(OFFRES_FILIERE, claire).andExpect(content().string(not(containsString(TITRE))));
        for (String tuteur : new String[] {"paul.garnier", "nadia.leroux"}) {
            MockHttpSession session = connecter(tuteur);
            lire(page(id), session).andExpect(content().string(stringContainsInOrder(
                    "Motif du refus", MOTIF, "Historique", "Claire Fontaine", "Soumise", "Brouillon", MOTIF)));
            modifier(id, saisie("titre", "Corrigé par " + tuteur), version(id), session)
                    .andExpect(flash().attributeExists("confirmation"));
        }
        assertThat(nombreDeChangements(id)).isEqualTo(3);
    }

    @Test
    @DisplayName("CA-03.2 – T-03.7 : après une nouvelle soumission, Claire lit l'ancien motif dans l'historique")
    void gardeLAncienMotif() throws Exception {
        Long id = donnees.offreSoumise(TITRE);
        MockHttpSession claire = connecter("claire.fontaine");
        MockHttpSession paul = connecter("paul.garnier");
        refuser(id, MOTIF, claire);
        soumettre(id, paul);

        lire(decision(id), claire).andExpect(content().string(stringContainsInOrder("Historique", MOTIF)));
        lire(page(id), paul).andExpect(content().string(not(containsString("Motif du refus"))));
    }

    @Test
    @DisplayName("CA-03.2 – T-03.8 : un motif de 1 000 caractères avec retours à la ligne est accepté")
    void accepteLeMotifLePlusLong() throws Exception {
        Long id = donnees.offreSoumise(TITRE);
        String motif = "m".repeat(499) + "\r\n" + "m".repeat(500);

        refuser(id, motif, connecter("claire.fontaine")).andExpect(redirectedUrl(OFFRES_FILIERE));

        assertThat(jdbc.queryForObject("SELECT motif FROM changement_offre WHERE motif IS NOT NULL", String.class))
                .hasSize(1000).doesNotContain("\r");
    }

    @Test
    @DisplayName("CA-03.2 – T-03.8 : un motif contenant du HTML est affiché comme du texte")
    void echappeLeMotif() throws Exception {
        Long id = donnees.offreSoumise(TITRE);
        refuser(id, "<script>alerte()</script>", connecter("claire.fontaine"));

        lire(page(id), connecter("paul.garnier"))
                .andExpect(content().string(containsString("&lt;script&gt;alerte()")))
                .andExpect(content().string(not(containsString("<script>"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "\u2003"})
    @DisplayName("CA-03.3 – T-03.9 : un refus sans motif donne un message sur le champ")
    void exigeUnMotif(String motif) throws Exception {
        Long id = donnees.offreSoumise(TITRE);
        MockHttpSession claire = connecter("claire.fontaine");
        String avant = etatDesOffres();

        refuser(id, motif, claire).andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"motif-erreur\"")))
                .andExpect(content().string(containsString("Saisissez un motif.")));
        envoyer(decision(id) + "/refuser", new LinkedMultiValueMap<>(), claire)
                .andExpect(content().string(containsString("Saisissez un motif.")));

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-03.3 – T-03.9 : un motif de 1 001 caractères donne un message et reste affiché")
    void refuseUnMotifTropLong() throws Exception {
        Long id = donnees.offreSoumise(TITRE);
        String motif = "m".repeat(1001);
        String avant = etatDesOffres();

        refuser(id, motif, connecter("claire.fontaine")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Le motif doit contenir 1000 caractères au plus.")))
                .andExpect(content().string(containsString(motif)));

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"PUBLIEE", "POURVUE"})
    @DisplayName("CA-03.3 – T-03.10 : une offre publiée ou pourvue n'est ni publiée ni refusée")
    void refuseUneSecondeDecision(StatutOffre statut) throws Exception {
        Long id = donnees.offreInformatique(TITRE, "Projet", "Orléans", statut);
        MockHttpSession claire = connecter("claire.fontaine");
        String avant = etatDesOffres();

        publier(id, claire).andExpect(redirectedUrl(decision(id))).andExpect(flash().attributeExists("erreur"));
        refuser(id, MOTIF, claire).andExpect(redirectedUrl(decision(id)))
                .andExpect(flash().attributeExists("erreur"));
        refuser(id, "", claire).andExpect(redirectedUrl(decision(id)))
                .andExpect(flash().attributeExists("erreur"));

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-03.1 – T-03.15 : Claire voit les offres de sa filière, les soumises d'abord, sans brouillon")
    void listeSaFiliere() throws Exception {
        donnees.offreInformatique("Offre A", "Projet", "Orléans", PUBLIEE);
        donnees.offreInformatique("Offre B", "Projet", "Orléans", POURVUE);
        donnees.offreInformatique("Offre C", "Projet", "Orléans", BROUILLON);
        donnees.offreInformatique("Offre D", "Projet", "Orléans", SOUMISE);
        donnees.offreGestion("Offre E", SOUMISE);

        lire(OFFRES_FILIERE, connecter("claire.fontaine")).andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("Offre D", "Offre A", "Offre B")))
                .andExpect(content().string(not(containsString("Offre C"))))
                .andExpect(content().string(not(containsString("Offre E"))));
    }

    @Test
    @DisplayName("CA-03.1 – T-03.15 : l'accueil mène à une liste, qui dit quand elle est vide")
    void listeVide() throws Exception {
        MockHttpSession claire = connecter("claire.fontaine");

        lire("/", claire).andExpect(content().string(containsString("href=\"" + OFFRES_FILIERE + "\"")));
        lire(OFFRES_FILIERE, claire).andExpect(content().string(containsString("Aucune offre")));
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"SOUMISE", "PUBLIEE", "POURVUE"})
    @DisplayName("CA-03.1 – T-03.15 : publier et refuser ne sont proposés que pour une offre soumise")
    void proposeLesDecisions(StatutOffre statut) throws Exception {
        Long id = donnees.offreInformatique(TITRE, "Projet", "Orléans", statut);

        String page = lire(decision(id), connecter("claire.fontaine")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(page.contains(decision(id) + "/publier")).isEqualTo(statut == SOUMISE);
        assertThat(page.contains(decision(id) + "/refuser")).isEqualTo(statut == SOUMISE);
    }
}
