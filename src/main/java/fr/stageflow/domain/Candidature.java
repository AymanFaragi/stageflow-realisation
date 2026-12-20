package fr.stageflow.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import java.time.Instant;

/**
 * Candidature d'un étudiant à une offre. Une seule candidature par couple (offre, étudiant).
 */
@Entity
@Table(name = "candidature",
        uniqueConstraints = @UniqueConstraint(name = "uk_candidature_offre_etudiant",
                columnNames = {"offre_id", "etudiant_id"}))
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @ManyToOne(optional = false)
    private Offre offre;

    @ManyToOne(optional = false)
    private Utilisateur etudiant;

    @Column(name = "lettre_motivation", nullable = false, length = 5000)
    private String lettreMotivation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCandidature statut;

    @Column(name = "date_depot", nullable = false)
    private Instant dateDepot;

    protected Candidature() {
        // requis par JPA
    }

    public Candidature(Offre offre, Utilisateur etudiant, String lettreMotivation, Instant dateDepot) {
        this.offre = offre;
        this.etudiant = etudiant;
        this.lettreMotivation = lettreMotivation;
        this.dateDepot = dateDepot;
        this.statut = StatutCandidature.SOUMISE;
    }

    /**
     * @return l'ancien statut
     */
    public StatutCandidature changerStatut(StatutCandidature cible) {
        if (!statut.peutPasserA(cible)) {
            throw new TransitionInterditeException(
                    "Passage de la candidature de « " + statut.getLibelle() + " » à « "
                            + (cible == null ? "?" : cible.getLibelle()) + " » interdit.");
        }
        StatutCandidature ancien = statut;
        statut = cible;
        return ancien;
    }

    public boolean isActive() {
        return statut.isActif();
    }

    public Long getId() {
        return id;
    }

    public long getVersion() {
        return version;
    }

    public Offre getOffre() {
        return offre;
    }

    public Utilisateur getEtudiant() {
        return etudiant;
    }

    public String getLettreMotivation() {
        return lettreMotivation;
    }

    public StatutCandidature getStatut() {
        return statut;
    }

    public Instant getDateDepot() {
        return dateDepot;
    }
}
