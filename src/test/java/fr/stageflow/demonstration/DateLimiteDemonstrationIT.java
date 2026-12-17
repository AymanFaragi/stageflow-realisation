package fr.stageflow.demonstration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DateLimiteDemonstrationIT {

    private static final String MOT_DE_PASSE = UUID.randomUUID().toString();
    private static final String O3 = "Administrateur réseau";

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void fixerLeMotDePasse(DynamicPropertyRegistry proprietes) {
        proprietes.add("STAGEFLOW_DEMO_PASSWORD", () -> MOT_DE_PASSE);
    }

    @Test
    @DisplayName("CA-09.2 – T-09.15 : chaque offre a la date limite de donnees.md § 6, comptée depuis J")
    void datesLimites() {
        LocalDate jour = LocalDate.now(ZoneId.of("Europe/Paris"));

        List<String> ecarts = jdbc.query("SELECT titre, date_limite FROM offre", (ligne, numero) ->
                ligne.getString(1) + "|" + (ligne.getObject(2, LocalDate.class).toEpochDay() - jour.toEpochDay()));

        assertThat(ecarts).containsExactlyInAnyOrder("Développeur web|30", "Testeur logiciel|20", O3 + "|-1",
                "Analyste de données|45", "Intégrateur web|15", "Support technique|30", "Développeur mobile|60",
                "Architecte cloud|40", "Assistanat comptable|30", "Contrôle de gestion|50");
    }

    @Test
    @DisplayName("CA-09.2 – T-09.15 : chaque soumission et chaque publication a lieu avant la date limite de l'offre")
    void historiqueAvantLaDateLimite() {
        assertThat(jdbc.queryForList("""
                SELECT o.titre FROM changement_offre c JOIN offre o ON o.id = c.offre_id
                WHERE c.nouveau_statut IN ('SOUMISE', 'PUBLIEE')
                  AND CAST(c.date_heure AT TIME ZONE 'Europe/Paris' AS DATE) > o.date_limite""", String.class))
                .isEmpty();
        assertThat(jdbc.queryForList("""
                SELECT c.statut FROM candidature c JOIN offre o ON o.id = c.offre_id
                JOIN utilisateur u ON u.id = c.etudiant_id WHERE o.titre = ? AND u.identifiant = 'ines.caron'""",
                String.class, O3)).containsExactly("EN_ETUDE");
    }

    @Test
    @DisplayName("CA-09.2 – T-09.15 : Lina voit 4 offres, sans O3, qui lui est interdite et refuse sa candidature")
    void linaNeVoitPasO3() throws Exception {
        MockHttpSession lina = connecter("lina.morel");
        Long o3 = jdbc.queryForObject("SELECT id FROM offre WHERE titre = ?", Long.class, O3);

        mvc.perform(get("/offres").session(lina)).andExpect(status().isOk())
                .andExpect(content().string(not(containsString(O3))))
                .andExpect(content().string(containsString("Développeur web")))
                .andExpect(content().string(containsString("Testeur logiciel")))
                .andExpect(content().string(containsString("Analyste de données")))
                .andExpect(content().string(containsString("Intégrateur web")));
        mvc.perform(get("/offres/" + o3).session(lina)).andExpect(status().isForbidden());
        mvc.perform(post("/offres/" + o3 + "/candidater").param("lettre", "Bonjour").session(lina).with(csrf()))
                .andExpect(redirectedUrl("/offres"))
                .andExpect(flash().attribute("erreur", containsString("date limite")));
        mvc.perform(get("/offres/" + o3).session(connecter("ines.caron"))).andExpect(status().isOk());
    }

    private MockHttpSession connecter(String identifiant) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin("/connexion").user("identifiant", identifiant)
                .password("motDePasse", MOT_DE_PASSE)).andReturn().getRequest().getSession(false);
    }
}
