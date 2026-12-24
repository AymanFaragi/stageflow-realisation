package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.StatutCandidature;
import java.time.Instant;

/** Une candidature dans la liste de celles reçues par une offre. L'envoi est la première ligne d'historique. */
public record CandidatureRecue(Long id, String etudiant, Instant envoi, StatutCandidature statut) {

    CandidatureRecue(Candidature candidature) {
        this(candidature.getId(), nomComplet(candidature), candidature.getHistorique().get(0).getDateHeure(),
                candidature.getStatut());
    }

    static String nomComplet(Candidature candidature) {
        return candidature.getEtudiant().getPrenom() + " " + candidature.getEtudiant().getNom();
    }
}
