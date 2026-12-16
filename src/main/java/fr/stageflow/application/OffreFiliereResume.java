package fr.stageflow.application;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutOffre;

/** Une offre dans la liste du responsable de la filière. */
public record OffreFiliereResume(Long id, String titre, String entreprise, StatutOffre statut) {

    OffreFiliereResume(Offre offre) {
        this(offre.getId(), offre.getTitre(), offre.getEntreprise().getNom(), offre.getStatut());
    }
}
