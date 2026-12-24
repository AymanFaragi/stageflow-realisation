package fr.stageflow.web;

import fr.stageflow.application.OffreAModifier;
import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.LimitesOffre;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.hibernate.validator.constraints.Range;
import org.springframework.format.annotation.DateTimeFormat;

/** Saisie d'une offre par un tuteur. Les messages sont dans messages.properties. */
public class OffreForm {

    @NotBlank(message = "{offre.titre.obligatoire}")
    @Size(max = LimitesOffre.TITRE, message = "{offre.titre.longueur}")
    private String titre;

    @NotBlank(message = "{offre.description.obligatoire}")
    @Size(max = LimitesOffre.DESCRIPTION, message = "{offre.description.longueur}")
    private String description;

    @NotNull(message = "{offre.filiere.obligatoire}")
    private Long filiereId;

    @NotNull(message = "{offre.duree.obligatoire}")
    @Range(min = LimitesOffre.DUREE_MIN, max = LimitesOffre.DUREE_MAX, message = "{offre.duree.limites}")
    private Integer dureeSemaines;

    @NotBlank(message = "{offre.lieu.obligatoire}")
    @Size(max = LimitesOffre.LIEU, message = "{offre.lieu.longueur}")
    private String lieu;

    @NotNull(message = "{offre.postes.obligatoire}")
    @Range(min = LimitesOffre.POSTES_MIN, max = LimitesOffre.POSTES_MAX, message = "{offre.postes.limites}")
    private Integer nombrePostes;

    /** Facultative pour un brouillon : le domaine l'exige à la soumission (D-34). */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateLimite;

    static OffreForm de(OffreAModifier offre) {
        OffreForm formulaire = new OffreForm();
        formulaire.titre = offre.contenu().titre();
        formulaire.description = offre.contenu().description();
        formulaire.filiereId = offre.filiereId();
        formulaire.dureeSemaines = offre.contenu().dureeSemaines();
        formulaire.lieu = offre.contenu().lieu();
        formulaire.nombrePostes = offre.contenu().nombrePostes();
        formulaire.dateLimite = offre.dateLimite();
        return formulaire;
    }

    /** À appeler seulement sur une saisie valide. */
    ContenuOffre contenu() {
        return new ContenuOffre(titre, description, dureeSemaines, lieu, nombrePostes);
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = viderSiBlanc(titre);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = normaliser(description);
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
        this.lieu = viderSiBlanc(lieu);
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

    /** Chaque retour à la ligne, envoyé en deux caractères, est ramené à un seul avant le contrôle de longueur. */
    static String normaliser(String texte) {
        return texte == null ? null : viderSiBlanc(texte.replace("\r\n", "\n").replace('\r', '\n'));
    }

    /** {@code NotBlank} ne reconnaît pas les espaces typographiques, que le domaine refuse : le champ est vidé. */
    private static String viderSiBlanc(String texte) {
        return texte != null && texte.isBlank() ? "" : texte;
    }
}
