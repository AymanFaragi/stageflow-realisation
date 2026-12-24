package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;

import fr.stageflow.domaine.StatutCandidature;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.util.LinkedMultiValueMap;

/** Gestes communs aux tests du traitement des candidatures par le tuteur. */
abstract class SocleTraitement extends SocleCandidature {

    protected static final String RECUES = "/entreprise/candidatures/";
    protected static final String[] ACTIONS = {"etudier", "retenir", "refuser"};

    protected ResultActions agir(Long candidature, String action, MockHttpSession session) throws Exception {
        return envoyer(RECUES + candidature + "/" + action, new LinkedMultiValueMap<>(), session);
    }

    /**
     * Une candidature de cette personne dans le statut demandé. Les statuts que US-05 permet d'atteindre passent par
     * les actions de Paul ; acceptée et retirée sont écrites directement.
     */
    protected Long candidatureDans(String identifiant, Long offre, StatutCandidature statut) throws Exception {
        boolean atteignable = statut == SOUMISE || statut == EN_ETUDE || statut == StatutCandidature.RETENUE
                || statut == StatutCandidature.REFUSEE;
        if (!atteignable) {
            return donnees.candidature(identifiant, offre, statut);
        }
        Long id = donnees.candidature(identifiant, offre, SOUMISE);
        if (statut != SOUMISE) {
            MockHttpSession paul = connecter("paul.garnier");
            agir(id, "etudier", paul).andExpect(flash().attributeExists("confirmation"));
            if (statut != EN_ETUDE) {
                agir(id, statut == StatutCandidature.RETENUE ? "retenir" : "refuser", paul)
                        .andExpect(flash().attributeExists("confirmation"));
            }
        }
        return id;
    }

    protected String statut(Long candidature) {
        return jdbc.queryForObject("SELECT statut FROM candidature WHERE id = ?", String.class, candidature);
    }

    protected Long offreAUnPoste(String titre) {
        Long id = offrePubliee(titre);
        jdbc.update("UPDATE offre SET nombre_postes = 1 WHERE id = ?", id);
        return id;
    }
}
