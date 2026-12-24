package fr.stageflow.domaine;

/** Limites de saisie d'une offre (D-22) et du motif de son refus (D-25). Les longueurs sont des maximums. */
public final class LimitesOffre {

    public static final int TITRE = 150;
    public static final int DESCRIPTION = 5000;
    public static final int LIEU = 100;
    public static final int MOTIF = 1000;
    public static final int DUREE_MIN = 1;
    public static final int DUREE_MAX = 52;
    public static final int POSTES_MIN = 1;
    public static final int POSTES_MAX = 50;

    private LimitesOffre() {
        // Constantes seulement.
    }
}
