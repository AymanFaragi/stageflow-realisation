package fr.stageflow.service;

/**
 * Candidature refusée parce que la date limite de candidature de l'offre est passée (EF-06).
 */
public class CandidaturesClosesException extends RegleMetierException {

    private static final long serialVersionUID = 1L;

    public CandidaturesClosesException(String message) {
        super(message);
    }
}
