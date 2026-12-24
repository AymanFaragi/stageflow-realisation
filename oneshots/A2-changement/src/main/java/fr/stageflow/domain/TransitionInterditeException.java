package fr.stageflow.domain;

/**
 * Levée lorsqu'un changement de statut ne respecte pas le cycle de vie.
 */
public class TransitionInterditeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TransitionInterditeException(String message) {
        super(message);
    }
}
