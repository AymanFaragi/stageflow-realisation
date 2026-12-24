package fr.stageflow.web;

import fr.stageflow.domaine.LimitesOffre;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Motif du refus d'une offre, saisi par le responsable. Les messages sont dans messages.properties. */
public class RefusForm {

    @NotBlank(message = "{refus.motif.obligatoire}")
    @Size(max = LimitesOffre.MOTIF, message = "{refus.motif.longueur}")
    private String motif;

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = OffreForm.normaliser(motif);
    }
}
