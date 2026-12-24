package fr.stageflow.web;

import fr.stageflow.domaine.LimitesCandidature;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Lettre de motivation saisie par l'étudiant. Les messages sont dans messages.properties. */
public class CandidatureForm {

    @NotBlank(message = "{candidature.lettre.obligatoire}")
    @Size(max = LimitesCandidature.LETTRE, message = "{candidature.lettre.longueur}")
    private String lettre;

    public String getLettre() {
        return lettre;
    }

    public void setLettre(String lettre) {
        this.lettre = OffreForm.normaliser(lettre);
    }
}
