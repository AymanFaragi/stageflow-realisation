package fr.stageflow.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import fr.stageflow.SocleIntegration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/** Gestes communs aux tests des pages du tuteur. */
abstract class SocleEntreprise extends SocleIntegration {

    protected static final String OFFRES = "/entreprise/offres";

    @Autowired
    protected JdbcTemplate jdbc;

    /** La saisie du premier cas de CA-02.1, avec une date limite à J+30 depuis C-01. */
    protected MultiValueMap<String, String> saisie() {
        MultiValueMap<String, String> champs = new LinkedMultiValueMap<>();
        champs.setAll(Map.of("titre", "Développeur Java", "description", "Participer à un projet",
                "filiereId", donnees.idInformatique().toString(), "dureeSemaines", "12", "lieu", "Orléans",
                "nombrePostes", "2", "dateLimite", donnees.dansTrenteJours().toString()));
        return champs;
    }

    protected MultiValueMap<String, String> saisie(String champ, String valeur) {
        MultiValueMap<String, String> champs = saisie();
        champs.set(champ, valeur);
        return champs;
    }

    protected ResultActions lire(String adresse, MockHttpSession session) throws Exception {
        return mvc.perform(get(adresse).session(session));
    }

    protected ResultActions envoyer(String adresse, MultiValueMap<String, String> champs, MockHttpSession session)
            throws Exception {
        return mvc.perform(post(adresse).params(champs).session(session).with(csrf()));
    }

    protected ResultActions creer(MultiValueMap<String, String> champs, MockHttpSession session) throws Exception {
        return envoyer(OFFRES, champs, session);
    }

    protected ResultActions modifier(Long id, MultiValueMap<String, String> champs, long version,
            MockHttpSession session) throws Exception {
        champs.set("version", Long.toString(version));
        return envoyer(page(id) + "/modifier", champs, session);
    }

    protected ResultActions soumettre(Long id, MockHttpSession session) throws Exception {
        return envoyer(page(id) + "/soumettre", new LinkedMultiValueMap<>(), session);
    }

    protected static String page(Long id) {
        return OFFRES + "/" + id;
    }

    protected long version(Long id) {
        return jdbc.queryForObject("SELECT version FROM offre WHERE id = ?", Long.class, id);
    }

    protected int nombreDeChangements(Long id) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM changement_offre WHERE offre_id = ?", Integer.class, id);
    }

    /** Tout ce que la base contient sur les offres, pour constater que rien n'a changé. */
    protected String etatDesOffres() {
        return jdbc.queryForList("SELECT * FROM offre ORDER BY id").toString()
                + jdbc.queryForList("SELECT * FROM changement_offre ORDER BY id");
    }
}
