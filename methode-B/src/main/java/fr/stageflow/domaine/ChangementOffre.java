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

/** Une ligne de l'historique d'une offre (RG-02). Elle n'est jamais modifiée. */
@Entity
public class ChangementOffre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Offre offre;

    @ManyToOne(fetch = FetchType.LAZY)
    private Utilisateur auteur;

    private Instant dateHeure;

    @Enumerated(EnumType.STRING)
    private StatutOffre ancienStatut;

    @Enumerated(EnumType.STRING)
    private StatutOffre nouveauStatut;

    /** Vrai si le changement est la conséquence d'une autre action (D-14). */
    private boolean automatique;

    private String motif;

    protected ChangementOffre() {
        // Requis par JPA.
    }

    ChangementOffre(Offre offre, Utilisateur auteur, Instant dateHeure, StatutOffre ancienStatut,
            StatutOffre nouveauStatut, String motif, boolean automatique) {
        this.offre = offre;
        this.auteur = auteur;
        this.dateHeure = dateHeure;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.motif = motif;
        this.automatique = automatique;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public Instant getDateHeure() {
        return dateHeure;
    }

    /** Vide pour la création de l'offre. */
    public StatutOffre getAncienStatut() {
        return ancienStatut;
    }

    public StatutOffre getNouveauStatut() {
        return nouveauStatut;
    }

    /** Présent seulement pour un refus, de soumise à brouillon (D-25). */
    public String getMotif() {
        return motif;
    }

    public boolean isAutomatique() {
        return automatique;
    }
}
