package fr.stageflow.web;

import org.springframework.mock.web.MockHttpSession;

/** Gestes communs aux tests du tableau de bord d'une filière. */
abstract class SocleTableauDeBord extends SocleEntreprise {

    protected static final Long INEXISTANTE = 999999L;

    protected static String tableauDeBord(Long filiereId) {
        return "/filieres/" + filiereId + "/tableau-de-bord";
    }

    /** La page du tableau de bord, sans les blancs entre les balises. */
    protected String lireLeTableauDeBord(Long filiereId, MockHttpSession session) throws Exception {
        return lire(tableauDeBord(filiereId), session).andReturn().getResponse().getContentAsString()
                .replaceAll(">\\s+<", "><");
    }

    /** Une ligne du tableau : son libellé, puis sa valeur. */
    protected static String indicateur(String libelle, String valeur) {
        return "<th scope=\"row\">" + libelle + "</th><td>" + valeur + "</td>";
    }

    /** La ligne du taux, avec le nombre d'étudiants placés. */
    protected static String taux(String valeur, String detail) {
        return "<th scope=\"row\">Taux de placement</th><td><span>" + valeur.replace(' ', '\u00a0') + "</span> ("
                + detail + ")</td>";
    }
}
