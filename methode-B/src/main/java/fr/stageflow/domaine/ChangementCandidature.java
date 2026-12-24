package fr.stageflow.domaine;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

/** Une ligne de l'historique d'une candidature (RG-02). Elle n'est jamais modifiée. */
@Entity
public class ChangementCandidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Candidature candidature;

    @ManyToOne(fetch = FetchType.LAZY)
    private Utilisateur auteur;

    private Instant dateHeure;

    @Enumerated(EnumType.STRING)
    private StatutCandidature ancienStatut;

    @Enumerated(EnumType.STRING)
    private StatutCandidature nouveauStatut;

    /** Vrai si le changement est la conséquence d'une autre action (D-14). */
    private boolean automatique;

    protected ChangementCandidature() {
        // Requis par JPA.
    }

    ChangementCandidature(Candidature candidature, Utilisateur auteur, Instant dateHeure,
            StatutCandidature ancienStatut, StatutCandidature nouveauStatut, boolean automatique) {
        this.candidature = candidature;
        this.auteur = auteur;
        this.dateHeure = dateHeure;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.automatique = automatique;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public Instant getDateHeure() {
        return dateHeure;
    }

    /** Vide pour l'envoi de la candidature. */
    public StatutCandidature getAncienStatut() {
        return ancienStatut;
    }

    public StatutCandidature getNouveauStatut() {
        return nouveauStatut;
    }

    public boolean isAutomatique() {
        return automatique;
    }
}
