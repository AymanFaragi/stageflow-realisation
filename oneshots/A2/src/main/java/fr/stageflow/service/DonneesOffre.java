package fr.stageflow.service;

/**
 * Contenu saisi d'une offre (EF-03).
 */
public record DonneesOffre(String titre, String description, Long filiereId, Integer dureeSemaines,
                           String lieu, Integer nombrePostes) {
}
