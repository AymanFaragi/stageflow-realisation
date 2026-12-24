package fr.stageflow.application;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutOffre;

/** Une offre dans la liste des tuteurs de l'entreprise. */
public record OffreEntrepriseResume(Long id, String titre, String filiere, StatutOffre statut) {

    OffreEntrepriseResume(Offre offre) {
        this(offre.getId(), offre.getTitre(), offre.getFiliere().getNom(), offre.getStatut());
    }
}
