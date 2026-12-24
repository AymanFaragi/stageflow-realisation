package fr.stageflow.web;

import static fr.stageflow.domaine.StatutOffre.PUBLIEE;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/** Gestes communs aux tests des candidatures de l'étudiant. */
abstract class SocleCandidature extends SocleEntreprise {

    protected static final String CANDIDATURES = "/candidatures";
    protected static final String LETTRE = "Votre projet m'intéresse.";

    protected Long offrePubliee(String titre) {
        return donnees.offreInformatique(titre, "Participer à un projet", "Orléans", PUBLIEE);
    }

    protected ResultActions candidater(Long offre, String lettre, MockHttpSession session) throws Exception {
        MultiValueMap<String, String> champs = new LinkedMultiValueMap<>();
        champs.set("lettre", lettre);
        return envoyer(envoi(offre), champs, session);
    }

    protected static String envoi(Long offre) {
        return offre(offre) + "/candidater";
    }

    protected static String offre(Long offre) {
        return "/offres/" + offre;
    }

    /** Tout ce que la base contient sur les candidatures, pour constater que rien n'a changé. */
    protected String etatDesCandidatures() {
        return jdbc.queryForList("SELECT * FROM candidature ORDER BY id").toString()
                + jdbc.queryForList("SELECT * FROM changement_candidature ORDER BY id");
    }
}
