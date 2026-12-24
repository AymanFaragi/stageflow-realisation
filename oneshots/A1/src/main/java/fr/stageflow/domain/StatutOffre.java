package fr.stageflow.domain;

/**
 * Cycle de vie d'une offre (RG-01) : brouillon → soumise → publiée → pourvue.
 * Seule exception, prévue par EF-04 : une offre soumise refusée revient en brouillon.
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

    public boolean peutPasserA(StatutOffre cible) {
        return switch (this) {
            case BROUILLON -> cible == SOUMISE;
            case SOUMISE -> cible == PUBLIEE || cible == BROUILLON;
            case PUBLIEE -> cible == POURVUE;
            case POURVUE -> false;
        };
    }
}
