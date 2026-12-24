package fr.stageflow.application;

import java.util.List;

/** Toutes les candidatures d'un étudiant, avec le nombre d'actives et la limite (EF-06). */
public record CandidaturesEtudiant(List<CandidatureResume> liste, long actives, int maximum) {
}
