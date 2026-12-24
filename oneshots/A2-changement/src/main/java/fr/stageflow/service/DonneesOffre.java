package fr.stageflow.service;

import java.time.LocalDate;

/**
 * Contenu saisi d'une offre (EF-03), dont la date limite de candidature (incluse).
 */
public record DonneesOffre(String titre, String description, Long filiereId, Integer dureeSemaines,
                           String lieu, Integer nombrePostes, LocalDate dateLimite) {
}
