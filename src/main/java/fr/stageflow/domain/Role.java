package fr.stageflow.domain;

/** Rôle unique d'un utilisateur de StageFlow Lite. */
public enum Role {
    ETUDIANT("Étudiant"),
    TUTEUR("Tuteur entreprise"),
    RESPONSABLE("Responsable de filière");

    private final String libelle;

    Role(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
