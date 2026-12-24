package fr.stageflow.service;

import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;

import java.util.Map;

/**
 * Indicateurs d'une filière (EF-10).
 *
 * @param offresParStatut       nombre d'offres de la filière par statut
 * @param totalOffres           nombre total d'offres de la filière
 * @param candidaturesParStatut nombre de candidatures reçues par les offres de la filière, par statut
 * @param totalCandidatures     nombre total de candidatures reçues par les offres de la filière
 * @param nombreEtudiants       nombre d'étudiants de la filière
 * @param etudiantsPlaces       nombre d'étudiants de la filière ayant accepté un stage
 */
public record TableauDeBord(Map<StatutOffre, Long> offresParStatut, long totalOffres,
                            Map<StatutCandidature, Long> candidaturesParStatut, long totalCandidatures,
                            long nombreEtudiants, long etudiantsPlaces) {

    /**
     * Taux de placement en pourcentage (0 si la filière n'a aucun étudiant).
     */
    public double tauxPlacement() {
        if (nombreEtudiants == 0) {
            return 0.0;
        }
        return 100.0 * etudiantsPlaces / nombreEtudiants;
    }
}
