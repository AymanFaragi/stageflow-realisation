package fr.stageflow.domain;

/** Levée lorsqu'un changement de statut ne respecte pas le cycle de vie. */
public class TransitionInterditeException extends RuntimeException {

    public TransitionInterditeException(String message) {
        super(message);
    }
}
