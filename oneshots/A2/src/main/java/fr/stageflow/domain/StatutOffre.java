package fr.stageflow.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cycle de vie d'une offre (RG-01) : brouillon → soumise → publiée → pourvue.
 * Seule exception, imposée par EF-04 : une offre soumise refusée revient en brouillon.
 */
public enum StatutOffre {
    BROUILLON("Brouillon"),
    SOUMISE("Soumise"),
    PUBLIEE("Publiée"),
    POURVUE("Pourvue");

    private final String libelle;

    StatutOffre(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /**
     * @return les statuts atteignables depuis ce statut
     */
    public Set<StatutOffre> suivantsAutorises() {
        return switch (this) {
            case BROUILLON -> EnumSet.of(SOUMISE);
            case SOUMISE -> EnumSet.of(PUBLIEE, BROUILLON);
            case PUBLIEE -> EnumSet.of(POURVUE);
            case POURVUE -> EnumSet.noneOf(StatutOffre.class);
        };
    }

    public boolean peutPasserA(StatutOffre cible) {
        return cible != null && suivantsAutorises().contains(cible);
    }
}
