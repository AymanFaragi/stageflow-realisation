package fr.stageflow.service;

import java.time.LocalDate;

/**
 * Contenu saisi par le tuteur pour une offre (EF-03). La validation est faite ici,
 * côté serveur, quel que soit le canal d'entrée. La date limite de candidature est facultative
 * sur un brouillon : elle est exigée, et contrôlée, au moment de la soumission.
 */
public record OffreDonnees(String titre, String description, Long filiereId, Integer dureeSemaines,
                           String lieu, Integer nombrePostes, LocalDate dateLimite) {

    public static final int TITRE_MAX = 150;
    public static final int DESCRIPTION_MAX = 5000;
    public static final int LIEU_MAX = 120;
    public static final int DUREE_MIN = 1;
    public static final int DUREE_MAX = 52;
    public static final int POSTES_MIN = 1;
    public static final int POSTES_MAX = 50;

    public OffreDonnees {
        titre = titre == null ? null : titre.strip();
        description = description == null ? null : description.strip();
        lieu = lieu == null ? null : lieu.strip();
    }

    /** Vérifie la cohérence des données et lève une {@link RegleMetierException} sinon. */
    public void valider() {
        exigerTexte(titre, TITRE_MAX, "Le titre");
        exigerTexte(description, DESCRIPTION_MAX, "La description");
        exigerTexte(lieu, LIEU_MAX, "Le lieu");
        if (filiereId == null) {
            throw new RegleMetierException("La filière ciblée est obligatoire.");
        }
        exigerEntre(dureeSemaines, DUREE_MIN, DUREE_MAX, "La durée (en semaines)");
        exigerEntre(nombrePostes, POSTES_MIN, POSTES_MAX, "Le nombre de postes");
    }

    private static void exigerTexte(String valeur, int max, String libelle) {
        if (valeur == null || valeur.isBlank()) {
            throw new RegleMetierException(libelle + " est obligatoire.");
        }
        if (valeur.length() > max) {
            throw new RegleMetierException(libelle + " ne doit pas dépasser " + max + " caractères.");
        }
    }

    private static void exigerEntre(Integer valeur, int min, int max, String libelle) {
        if (valeur == null || valeur < min || valeur > max) {
            throw new RegleMetierException(libelle + " doit être compris entre " + min + " et " + max + ".");
        }
    }
}
