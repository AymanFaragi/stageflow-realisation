package fr.stageflow.application;

import java.math.BigDecimal;

/**
 * Les indicateurs d'une filière (EF-10, D-20). Les brouillons et les candidatures n'y sont que des nombres (D-12).
 *
 * @param tauxDePlacement à une décimale, ou {@code null} si la filière n'a aucun étudiant
 */
public record TableauDeBord(String filiere, long brouillons, long soumises, long publiees, long pourvues,
        long candidatures, long etudiantsPlaces, long etudiants, BigDecimal tauxDePlacement) {
}
