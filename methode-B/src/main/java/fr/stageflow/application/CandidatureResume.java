package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.StatutCandidature;

/** Une candidature dans la liste de l'étudiant. */
public record CandidatureResume(Long id, String offre, String entreprise, StatutCandidature statut) {

    CandidatureResume(Candidature candidature) {
        this(candidature.getId(), candidature.getOffre().getTitre(),
                candidature.getOffre().getEntreprise().getNom(), candidature.getStatut());
    }
}
