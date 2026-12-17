package fr.stageflow.application;

import java.time.LocalDate;

/**
 * Où en est l'étudiant pour une offre qu'il lit : sa candidature s'il en a envoyé une, sinon ce qui l'empêche de
 * candidater. Si les deux sont vides, il peut candidater, jusqu'à la date limite incluse.
 */
public record SituationCandidature(Long candidatureId, String empechement, LocalDate dateLimite) {
}
