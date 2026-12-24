package fr.stageflow.web;

import fr.stageflow.domain.Offre;
import fr.stageflow.service.DonneesOffre;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Formulaire de création et de modification d'une offre (EF-03).
 */
public class OffreForm {

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères.")
    private String titre;

    @NotBlank(message = "La description est obligatoire.")
    @Size(max = 4000, message = "La description ne doit pas dépasser 4000 caractères.")
    private String description;

    @NotNull(message = "La filière ciblée est obligatoire.")
    private Long filiereId;

    @NotNull(message = "La durée est obligatoire.")
    @Min(value = 1, message = "La durée doit être d'au moins 1 semaine.")
    @Max(value = 52, message = "La durée ne doit pas dépasser 52 semaines.")
    private Integer dureeSemaines;

    @NotBlank(message = "Le lieu est obligatoire.")
    @Size(max = 120, message = "Le lieu ne doit pas dépasser 120 caractères.")
    private String lieu;

    @NotNull(message = "Le nombre de postes est obligatoire.")
    @Min(value = 1, message = "Il faut au moins 1 poste.")
    @Max(value = 50, message = "Le nombre de postes ne doit pas dépasser 50.")
    private Integer nombrePostes;

    /** Facultative pour enregistrer un brouillon, obligatoire (et non passée) pour soumettre l'offre. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateLimite;

    public static OffreForm depuis(Offre offre) {
        OffreForm form = new OffreForm();
        form.titre = offre.getTitre();
        form.description = offre.getDescription();
        form.filiereId = offre.getFiliere().getId();
        form.dureeSemaines = offre.getDureeSemaines();
        form.lieu = offre.getLieu();
        form.nombrePostes = offre.getNombrePostes();
        form.dateLimite = offre.getDateLimite();
        return form;
    }

    public DonneesOffre versDonnees() {
        return new DonneesOffre(titre, description, filiereId, dureeSemaines, lieu, nombrePostes, dateLimite);
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getFiliereId() {
        return filiereId;
    }

    public void setFiliereId(Long filiereId) {
        this.filiereId = filiereId;
    }

    public Integer getDureeSemaines() {
        return dureeSemaines;
    }

    public void setDureeSemaines(Integer dureeSemaines) {
        this.dureeSemaines = dureeSemaines;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public Integer getNombrePostes() {
        return nombrePostes;
    }

    public void setNombrePostes(Integer nombrePostes) {
        this.nombrePostes = nombrePostes;
    }

    public LocalDate getDateLimite() {
        return dateLimite;
    }

    public void setDateLimite(LocalDate dateLimite) {
        this.dateLimite = dateLimite;
    }
}
