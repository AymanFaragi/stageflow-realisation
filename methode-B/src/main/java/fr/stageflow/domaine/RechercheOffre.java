package fr.stageflow.domaine;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Recherche d'offres par texte partiel, sans tenir compte de la casse ni des accents (D-21). Le mot-clé est
 * cherché dans le titre ou la description ; un critère vide ne filtre pas ; les deux critères se cumulent.
 */
public record RechercheOffre(String motCle, String lieu) {

    private static final Pattern ACCENTS = Pattern.compile("\\p{M}");

    public RechercheOffre {
        motCle = motCle == null ? "" : motCle.strip();
        lieu = lieu == null ? "" : lieu.strip();
    }

    public boolean estVide() {
        return motCle.isEmpty() && lieu.isEmpty();
    }

    public boolean correspond(Offre offre) {
        return (contient(offre.getTitre(), motCle) || contient(offre.getDescription(), motCle))
                && contient(offre.getLieu(), lieu);
    }

    private static boolean contient(String texte, String recherche) {
        return simplifier(texte).contains(simplifier(recherche));
    }

    private static String simplifier(String texte) {
        return ACCENTS.matcher(Normalizer.normalize(texte, Normalizer.Form.NFD)).replaceAll("")
                .toLowerCase(Locale.ROOT);
    }
}
