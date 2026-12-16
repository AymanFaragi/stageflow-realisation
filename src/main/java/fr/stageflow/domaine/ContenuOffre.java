package fr.stageflow.domaine;

/** Ce que le tuteur rédige dans une offre, hors filière ciblée. Un contenu hors limites ne peut pas exister (D-22). */
public record ContenuOffre(String titre, String description, int dureeSemaines, String lieu, int nombrePostes) {

    public ContenuOffre {
        verifierTexte("titre", titre, LimitesOffre.TITRE);
        verifierTexte("description", description, LimitesOffre.DESCRIPTION);
        verifierTexte("lieu", lieu, LimitesOffre.LIEU);
        verifierNombre("durée", dureeSemaines, LimitesOffre.DUREE_MIN, LimitesOffre.DUREE_MAX);
        verifierNombre("nombre de postes", nombrePostes, LimitesOffre.POSTES_MIN, LimitesOffre.POSTES_MAX);
    }

    private static void verifierTexte(String champ, String texte, int maximum) {
        if (texte == null || texte.isBlank() || texte.length() > maximum) {
            throw new RegleNonRespecteeException(
                    "Champ « %s » : de 1 à %d caractères.".formatted(champ, maximum));
        }
    }

    private static void verifierNombre(String champ, int nombre, int minimum, int maximum) {
        if (nombre < minimum || nombre > maximum) {
            throw new RegleNonRespecteeException(
                    "Champ « %s » : de %d à %d.".formatted(champ, minimum, maximum));
        }
    }
}
