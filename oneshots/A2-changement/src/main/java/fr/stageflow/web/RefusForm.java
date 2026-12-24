package fr.stageflow.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulaire de refus d'une offre par le responsable (EF-04).
 */
public class RefusForm {

    @NotBlank(message = "Le motif du refus est obligatoire.")
    @Size(max = 1000, message = "Le motif ne doit pas dépasser 1000 caractères.")
    private String motif;

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}
