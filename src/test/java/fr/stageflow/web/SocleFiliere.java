package fr.stageflow.web;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/** Gestes communs aux tests des pages du responsable. */
abstract class SocleFiliere extends SocleEntreprise {

    protected static final String OFFRES_FILIERE = "/filiere/offres";
    protected static final String MOTIF = "Préciser les missions";

    protected ResultActions publier(Long id, MockHttpSession session) throws Exception {
        return envoyer(decision(id) + "/publier", new LinkedMultiValueMap<>(), session);
    }

    protected ResultActions refuser(Long id, String motif, MockHttpSession session) throws Exception {
        MultiValueMap<String, String> champs = new LinkedMultiValueMap<>();
        champs.set("motif", motif);
        return envoyer(decision(id) + "/refuser", champs, session);
    }

    protected static String decision(Long id) {
        return OFFRES_FILIERE + "/" + id;
    }

    protected String statut(Long id) {
        return jdbc.queryForObject("SELECT statut FROM offre WHERE id = ?", String.class, id);
    }
}
