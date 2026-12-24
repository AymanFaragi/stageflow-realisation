package fr.stageflow.service;

import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;

import java.util.Map;

/**
 * Indicateurs d'une filière (EF-10).
 *
 * @param tauxPlacement pourcentage (0 à 100) d'étudiants de la filière ayant accepté un stage
 */
public record TableauDeBord(Filiere filiere,
                            Map<StatutOffre, Long> offresParStatut,
                            long totalOffres,
                            Map<StatutCandidature, Long> candidaturesParStatut,
                            long totalCandidatures,
                            long nombreEtudiants,
                            long etudiantsPlaces,
                            double tauxPlacement) {
}
