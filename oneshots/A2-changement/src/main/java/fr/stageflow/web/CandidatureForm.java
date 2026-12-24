package fr.stageflow.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de candidature (EF-06).
 */
public class CandidatureForm {

    @NotBlank(message = "La lettre de motivation est obligatoire.")
    @Size(max = 5000, message = "La lettre de motivation ne doit pas dépasser 5000 caractères.")
    private String lettreMotivation;

    public String getLettreMotivation() {
        return lettreMotivation;
    }

    public void setLettreMotivation(String lettreMotivation) {
        this.lettreMotivation = lettreMotivation;
    }
}
