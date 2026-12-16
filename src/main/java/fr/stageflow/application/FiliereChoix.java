package fr.stageflow.application;

import fr.stageflow.domaine.Filiere;

/** Une filière proposée dans un formulaire. */
public record FiliereChoix(Long id, String nom) {

    FiliereChoix(Filiere filiere) {
        this(filiere.getId(), filiere.getNom());
    }
}
