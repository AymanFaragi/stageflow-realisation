package fr.stageflow.service;

/** Levée lorsqu'une action viole une règle de gestion ; le message est affiché à l'utilisateur. */
public class RegleMetierException extends RuntimeException {

    public RegleMetierException(String message) {
        super(message);
    }
}
