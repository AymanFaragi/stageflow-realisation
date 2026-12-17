package fr.stageflow.web;

import fr.stageflow.JeuDeDonnees;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.util.LinkedMultiValueMap;

/** Base des tests de la date limite (US-09) : l'application croit être le 10 mars 2027 à 12 h, heure de Paris. */
@Import({JeuDeDonnees.class, SocleDateLimite.HorlogeDu10Mars.class})
abstract class SocleDateLimite extends SocleTraitement {

    protected static final String TITRE = "Développeur Java";
    protected static final LocalDate LE_9_MARS = LocalDate.of(2027, 3, 9);
    protected static final LocalDate LE_10_MARS = LocalDate.of(2027, 3, 10);
    protected static final LocalDate LE_9_AVRIL = LocalDate.of(2027, 4, 9);

    @TestConfiguration
    static class HorlogeDu10Mars {

        @Bean
        @Primary
        Clock horlogeDu10Mars() {
            return Clock.fixed(Instant.parse("2027-03-10T11:00:00Z"), ZoneOffset.UTC);
        }
    }

    protected ResultActions publier(Long id, MockHttpSession session) throws Exception {
        return envoyer(decision(id) + "/publier", new LinkedMultiValueMap<>(), session);
    }

    protected static String decision(Long id) {
        return "/filiere/offres/" + id;
    }

    protected String statutOffre(Long id) {
        return jdbc.queryForObject("SELECT statut FROM offre WHERE id = ?", String.class, id);
    }

    protected LocalDate dateLimite(Long id) {
        return jdbc.queryForObject("SELECT date_limite FROM offre WHERE id = ?", LocalDate.class, id);
    }

    protected Long idDe(String titre) {
        return jdbc.queryForObject("SELECT id FROM offre WHERE titre = ?", Long.class, titre);
    }

    protected int candidaturesDe(String identifiant) {
        return jdbc.queryForObject("""
                SELECT COUNT(*) FROM candidature c JOIN utilisateur u ON u.id = c.etudiant_id
                WHERE u.identifiant = ?""", Integer.class, identifiant);
    }
}
