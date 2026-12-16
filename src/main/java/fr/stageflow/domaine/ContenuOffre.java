package fr.stageflow.domaine;

/** Ce que le tuteur rédige dans une offre, hors filière ciblée. */
public record ContenuOffre(String titre, String description, int dureeSemaines, String lieu, int nombrePostes) {
}
