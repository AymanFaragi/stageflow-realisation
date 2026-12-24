package fr.stageflow.application;

import fr.stageflow.domaine.Offre;

/** Une offre affichée en entier. */
public record OffreDetail(String titre, String description, String entreprise, String lieu, int dureeSemaines,
        int nombrePostes) {

    OffreDetail(Offre offre) {
        this(offre.getTitre(), offre.getDescription(), offre.getEntreprise().getNom(), offre.getLieu(),
                offre.getDureeSemaines(), offre.getNombrePostes());
    }
}
