package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutOffre.BROUILLON;
import static fr.stageflow.domaine.StatutOffre.PUBLIEE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import fr.stageflow.domaine.StatutOffre;
import java.time.LocalDate;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.util.MultiValueMap;

class DateLimiteIT extends SocleDateLimite {

    private static final String ERREUR = "erreur";

    @ParameterizedTest
    @ValueSource(strings = {"2027-03-10", "2027-04-09"})
    @DisplayName("CA-09.1 – T-09.8 : Paul soumet avec la date saisie, Claire publie, Lina lit la date sur l'offre")
    void soumetPuisLinaLitLaDate(String date) throws Exception {
        MockHttpSession paul = connecter("paul.garnier");
        creer(saisie("dateLimite", date), paul).andExpect(flash().attributeExists("confirmation"));
        Long id = idDe(TITRE);

        soumettre(id, paul).andExpect(redirectedUrl(page(id))).andExpect(flash().attributeExists("confirmation"));
        publier(id, connecter("claire.fontaine")).andExpect(flash().attributeExists("confirmation"));

        assertThat(statutOffre(id)).isEqualTo("PUBLIEE");
        assertThat(dateLimite(id)).isEqualTo(LocalDate.parse(date));
        lire(offre(id), connecter("lina.morel")).andExpect(status().isOk())
                .andExpect(content().string(containsString(affichee(LocalDate.parse(date)))));
    }

    @Test
    @DisplayName("CA-09.2 – T-09.9 : après la date limite, Hugo ne voit plus l'offre et ne peut plus y candidater")
    void hugoNeVoitPlusLOffre() throws Exception {
        Long id = donnees.offreInformatique(TITRE, PUBLIEE, LE_9_MARS);
        candidatureDans("lina.morel", id, EN_ETUDE);
        MockHttpSession hugo = connecter("hugo.bernard");

        lire("/offres", hugo).andExpect(status().isOk()).andExpect(content().string(not(containsString(TITRE))));
        mvc.perform(get("/offres").param("motCle", "java").session(hugo))
                .andExpect(content().string(not(containsString(TITRE))));
        lire(offre(id), hugo).andExpect(status().isForbidden());
        candidater(id, LETTRE, hugo).andExpect(redirectedUrl("/offres"))
                .andExpect(flash().attribute(ERREUR, dateLimitePassee()));

        assertThat(candidaturesDe("hugo.bernard")).isZero();
    }

    @Test
    @DisplayName("CA-09.2 – T-09.9 : après la date limite, Lina, Paul et Claire lisent l'offre et sa date, Paul retient")
    void lesCandidaturesDejaDeposeesContinuent() throws Exception {
        Long id = donnees.offreInformatique(TITRE, PUBLIEE, LE_9_MARS);
        Long deLina = candidatureDans("lina.morel", id, EN_ETUDE);
        Matcher<String> avecSaDate = containsString(affichee(LE_9_MARS));

        lire(offre(id), connecter("lina.morel")).andExpect(status().isOk()).andExpect(content().string(avecSaDate));
        MockHttpSession paul = connecter("paul.garnier");
        agir(deLina, "retenir", paul).andExpect(flash().attributeExists("confirmation"));
        lire(page(id), paul).andExpect(status().isOk()).andExpect(content().string(avecSaDate));
        lire(decision(id), connecter("claire.fontaine")).andExpect(status().isOk())
                .andExpect(content().string(avecSaDate));

        assertThat(statut(deLina)).isEqualTo("RETENUE");
    }

    @Test
    @DisplayName("CA-09.2 – T-09.10 : le jour même de la date limite, Hugo trouve l'offre et sa candidature est soumise")
    void leJourMemeHugoCandidate() throws Exception {
        Long id = donnees.offreInformatique(TITRE, PUBLIEE, LE_10_MARS);
        MockHttpSession hugo = connecter("hugo.bernard");

        mvc.perform(get("/offres").param("motCle", "java").session(hugo))
                .andExpect(content().string(containsString(TITRE)));
        candidater(id, LETTRE, hugo).andExpect(redirectedUrlPattern("/candidatures/*"));

        assertThat(jdbc.queryForObject("SELECT statut FROM candidature", String.class)).isEqualTo("SOUMISE");
    }

    @Test
    @DisplayName("CA-09.3 – T-09.11 : un brouillon sans date limite ou daté du 9 mars n'est pas soumis")
    void soumissionRefusee() throws Exception {
        Long sansDate = donnees.brouillonDePaul("Sans date", null);
        Long passee = donnees.brouillonDePaul("Date passée", LE_9_MARS);
        MockHttpSession paul = connecter("paul.garnier");
        String avant = etatDesOffres();

        soumettre(sansDate, paul).andExpect(redirectedUrl(page(sansDate)))
                .andExpect(flash().attribute(ERREUR, containsString("Fixez une date limite")));
        soumettre(passee, paul).andExpect(redirectedUrl(page(passee)))
                .andExpect(flash().attribute(ERREUR, containsString("date limite de candidature est passée")));

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-09.3 – T-09.11 : Claire ne publie pas une offre soumise datée du 9 mars, elle peut la refuser")
    void publicationRefusee() throws Exception {
        Long id = donnees.offreSoumise(TITRE, LE_9_MARS);
        MockHttpSession claire = connecter("claire.fontaine");
        String avant = etatDesOffres();

        publier(id, claire).andExpect(redirectedUrl(decision(id)))
                .andExpect(flash().attribute(ERREUR, dateLimitePassee()));
        assertThat(etatDesOffres()).isEqualTo(avant);
        lire(decision(id), claire).andExpect(content().string(containsString("Refuser l’offre")));
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"SOUMISE", "PUBLIEE", "POURVUE"})
    @DisplayName("CA-09.3 – T-09.11 : la date limite d'une offre soumise, publiée ou pourvue ne change pas")
    void dateFigeeHorsBrouillon(StatutOffre statut) throws Exception {
        Long id = donnees.offreInformatique(TITRE, statut, LE_9_AVRIL);
        MockHttpSession paul = connecter("paul.garnier");
        String avant = etatDesOffres();

        modifier(id, saisie("dateLimite", "2027-05-01"), version(id), paul).andExpect(redirectedUrl(page(id)))
                .andExpect(flash().attribute(ERREUR, containsString("brouillon")));

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-09.3 – T-09.12 : un brouillon s'enregistre sans date limite, ou avec une date passée")
    void brouillonSansContrainte() throws Exception {
        MockHttpSession paul = connecter("paul.garnier");
        MultiValueMap<String, String> sansDate = saisie();
        sansDate.remove("dateLimite");

        creer(sansDate, paul).andExpect(flash().attributeExists("confirmation"));
        Long id = idDe(TITRE);
        assertThat(dateLimite(id)).isNull();
        lire(page(id), paul).andExpect(content().string(containsString("Non fixée")));
        modifier(id, saisie("dateLimite", "2027-03-09"), version(id), paul)
                .andExpect(flash().attributeExists("confirmation"));

        assertThat(dateLimite(id)).isEqualTo(LE_9_MARS);
        assertThat(statutOffre(id)).isEqualTo(BROUILLON.name());
    }

    @Test
    @DisplayName("CA-09.3 – T-09.12 : une date mal formée donne un message sur son champ et garde la saisie")
    void dateMalFormee() throws Exception {
        MockHttpSession paul = connecter("paul.garnier");

        creer(saisie("dateLimite", "2027-13-45"), paul).andExpect(status().isOk())
                .andExpect(view().name("entreprise/formulaire"))
                .andExpect(content().string(containsString("id=\"dateLimite-erreur\"")))
                .andExpect(content().string(containsString("Saisissez une date limite valide")))
                .andExpect(content().string(containsString("value=\"2027-13-45\"")));

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM offre", Integer.class)).isZero();
    }

    @Test
    @DisplayName("CA-09.3 – T-09.14 : la base refuse une offre hors brouillon sans date limite (I-13)")
    void contrainteEnBase() {
        Long id = donnees.brouillonDePaul("Sans date", null);

        assertThatThrownBy(() -> jdbc.update("UPDATE offre SET statut = 'SOUMISE' WHERE id = ?", id))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(jdbc.update("UPDATE offre SET date_limite = NULL WHERE id = ?", id)).isOne();
    }

    private static String affichee(LocalDate date) {
        return "%02d/%02d/%d".formatted(date.getDayOfMonth(), date.getMonthValue(), date.getYear());
    }

    private static Matcher<String> dateLimitePassee() {
        return containsString("date limite de candidature de cette offre est passée");
    }
}
