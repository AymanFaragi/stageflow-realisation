package fr.stageflow.application;

/** L'objet demandé n'existe pas. */
public class ObjetIntrouvableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ObjetIntrouvableException(String message) {
        super(message);
    }
}
