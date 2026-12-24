package fr.stageflow.web;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.util.LinkedMultiValueMap;

/** Gestes communs aux tests du retrait d'une candidature. */
abstract class SocleRetrait extends SocleAcceptation {

    protected static final String REFUS_RETRAIT = "Seule une candidature soumise ou en étude peut être retirée.";

    protected ResultActions retirer(Long candidature, MockHttpSession session) throws Exception {
        return envoyer(retrait(candidature), new LinkedMultiValueMap<>(), session);
    }

    protected static String retrait(Long candidature) {
        return CANDIDATURES + "/" + candidature + "/retirer";
    }

    protected int lignesDHistorique(Long candidature) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM changement_candidature WHERE candidature_id = ?",
                Integer.class, candidature);
    }
}
