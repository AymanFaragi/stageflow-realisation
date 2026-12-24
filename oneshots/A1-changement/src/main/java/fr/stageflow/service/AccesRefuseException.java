package fr.stageflow.service;

/** Levée lorsqu'un utilisateur tente d'accéder à une ressource qui ne le concerne pas (EF-02). */
public class AccesRefuseException extends RuntimeException {

    public AccesRefuseException(String message) {
        super(message);
    }
}
