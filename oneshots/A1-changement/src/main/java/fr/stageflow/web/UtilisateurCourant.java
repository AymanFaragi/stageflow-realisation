package fr.stageflow.web;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Injecte dans un paramètre de contrôleur l'entité {@link fr.stageflow.domain.Utilisateur}
 * correspondant à l'utilisateur authentifié, relue en base à chaque requête.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface UtilisateurCourant {
}
