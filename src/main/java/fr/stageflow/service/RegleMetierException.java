package fr.stageflow.service;

/**
 * Violation d'une règle de gestion ; le message est destiné à l'utilisateur.
 */
public class RegleMetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegleMetierException(String message) {
        super(message);
    }
}
