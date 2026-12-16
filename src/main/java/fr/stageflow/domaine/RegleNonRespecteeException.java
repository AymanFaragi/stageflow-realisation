package fr.stageflow.domaine;

/** Une règle de gestion interdit l'action. Le message, en français, est destiné à l'utilisateur. */
public class RegleNonRespecteeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegleNonRespecteeException(String message) {
        super(message);
    }
}
