package fr.stageflow.service;

import org.springframework.security.access.AccessDeniedException;

/**
 * Tentative d'accès à une ressource qui ne concerne pas l'utilisateur (EF-02).
 */
public class AccesRefuseException extends AccessDeniedException {

    private static final long serialVersionUID = 1L;

    public AccesRefuseException(String message) {
        super(message);
    }
}
