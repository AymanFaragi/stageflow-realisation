package fr.stageflow.web;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.util.LinkedMultiValueMap;

/** Gestes communs aux tests de l'acceptation d'un stage. */
abstract class SocleAcceptation extends SocleTraitement {

    protected ResultActions accepter(Long candidature, MockHttpSession session) throws Exception {
        return envoyer(acceptation(candidature), new LinkedMultiValueMap<>(), session);
    }

    protected static String acceptation(Long candidature) {
        return CANDIDATURES + "/" + candidature + "/accepter";
    }

    /** Auteur, ancien et nouveau statut, et mention automatique du dernier changement de la candidature. */
    protected String derniereLigne(Long candidature) {
        return jdbc.queryForObject("""
                SELECT u.identifiant || '|' || h.ancien_statut || '|' || h.nouveau_statut || '|'
                       || CASE WHEN h.automatique THEN 'auto' ELSE 'manuel' END
                FROM changement_candidature h JOIN utilisateur u ON u.id = h.auteur_id
                WHERE h.candidature_id = ? ORDER BY h.id DESC LIMIT 1""", String.class, candidature);
    }

    protected String statutDeLOffre(Long offre) {
        return jdbc.queryForObject("SELECT statut FROM offre WHERE id = ?", String.class, offre);
    }

    protected int acceptees(Long offre) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM candidature WHERE offre_id = ? AND statut = 'ACCEPTEE'",
                Integer.class, offre);
    }
}
