package fr.stageflow.domain;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Statuts d'une candidature.
 * <ul>
 *   <li>soumise → en étude (tuteur), retirée (étudiant), refusée (automatique : offre pourvue) ;</li>
 *   <li>en étude → retenue ou refusée (tuteur), retirée (étudiant), refusée (automatique) ;</li>
 *   <li>retenue → acceptée (étudiant), retirée (automatique : autre stage accepté),
 *       refusée (automatique : offre pourvue).</li>
 * </ul>
 * Refusée, retirée et acceptée sont des statuts terminaux.
 */
public enum StatutCandidature {
    SOUMISE("Soumise"),
    EN_ETUDE("En étude"),
    RETENUE("Retenue"),
    REFUSEE("Refusée"),
    RETIREE("Retirée"),
    ACCEPTEE("Acceptée");

    /** Statuts comptés comme « candidatures actives » (EF-06, EF-08). */
    public static final Set<StatutCandidature> ACTIFS =
            Collections.unmodifiableSet(EnumSet.of(SOUMISE, EN_ETUDE, RETENUE));

    private final String libelle;

    StatutCandidature(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public boolean estActif() {
        return ACTIFS.contains(this);
    }

    public boolean peutPasserA(StatutCandidature cible) {
        return switch (this) {
            case SOUMISE -> cible == EN_ETUDE || cible == RETIREE || cible == REFUSEE;
            case EN_ETUDE -> cible == RETENUE || cible == REFUSEE || cible == RETIREE;
            case RETENUE -> cible == ACCEPTEE || cible == RETIREE || cible == REFUSEE;
            case REFUSEE, RETIREE, ACCEPTEE -> false;
        };
    }
}
