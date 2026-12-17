package fr.stageflow.application;

/**
 * Où en est l'étudiant pour une offre qu'il lit : sa candidature s'il en a envoyé une, sinon ce qui l'empêche de
 * candidater. Si les deux sont vides, il peut candidater.
 */
public record SituationCandidature(Long candidatureId, String empechement) {
}
