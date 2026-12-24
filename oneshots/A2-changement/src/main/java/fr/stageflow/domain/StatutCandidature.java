package fr.stageflow.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cycle de vie d'une candidature.
 * <ul>
 *     <li>soumise → en étude → retenue | refusée (EF-07, par le tuteur) ;</li>
 *     <li>retenue → acceptée (EF-08, par l'étudiant) ;</li>
 *     <li>soumise | en étude → retirée (EF-09, par l'étudiant) ;</li>
 *     <li>toute candidature active → retirée lorsque l'étudiant accepte un autre stage (EF-08) ;</li>
 *     <li>toute candidature active → refusée lorsque l'offre devient pourvue.</li>
 * </ul>
 */
public enum StatutCandidature {
    SOUMISE("Soumise"),
    EN_ETUDE("En étude"),
    RETENUE("Retenue"),
    REFUSEE("Refusée"),
    RETIREE("Retirée"),
    ACCEPTEE("Acceptée");

    private static final Set<StatutCandidature> ACTIFS = EnumSet.of(SOUMISE, EN_ETUDE, RETENUE);

    private final String libelle;

    StatutCandidature(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /**
     * Une candidature active est une candidature encore en cours de traitement.
     */
    public boolean isActif() {
        return ACTIFS.contains(this);
    }

    public static Set<StatutCandidature> actifs() {
        return EnumSet.copyOf(ACTIFS);
    }

    public Set<StatutCandidature> suivantsAutorises() {
        return switch (this) {
            case SOUMISE -> EnumSet.of(EN_ETUDE, RETIREE, REFUSEE);
            case EN_ETUDE -> EnumSet.of(RETENUE, REFUSEE, RETIREE);
            case RETENUE -> EnumSet.of(ACCEPTEE, RETIREE, REFUSEE);
            case REFUSEE, RETIREE, ACCEPTEE -> EnumSet.noneOf(StatutCandidature.class);
        };
    }

    public boolean peutPasserA(StatutCandidature cible) {
        return cible != null && suivantsAutorises().contains(cible);
    }
}
