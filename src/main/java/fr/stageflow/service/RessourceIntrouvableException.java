package fr.stageflow.service;

/**
 * Ressource demandée inexistante.
 */
public class RessourceIntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
