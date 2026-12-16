package fr.stageflow.application;

import fr.stageflow.domaine.Offre;

/** Une offre dans la liste de recherche. */
public record OffreResume(Long id, String titre, String entreprise, String lieu, int dureeSemaines) {

    OffreResume(Offre offre) {
        this(offre.getId(), offre.getTitre(), offre.getEntreprise().getNom(), offre.getLieu(),
                offre.getDureeSemaines());
    }
}
