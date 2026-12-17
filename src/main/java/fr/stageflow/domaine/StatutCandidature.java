package fr.stageflow.domaine;

public enum StatutCandidature {
    SOUMISE,
    EN_ETUDE,
    RETENUE,
    ACCEPTEE,
    REFUSEE,
    RETIREE;

    /** Une candidature active compte dans la limite de l'étudiant ; les autres statuts sont finaux (D-04). */
    public boolean estActive() {
        return this == SOUMISE || this == EN_ETUDE || this == RETENUE;
    }
}
