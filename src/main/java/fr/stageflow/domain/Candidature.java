package fr.stageflow.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import java.time.LocalDateTime;
import java.util.Objects;

/** Candidature d'un étudiant à une offre. Une seule candidature par couple (offre, étudiant). */
@Entity
@Table(name = "candidature",
        uniqueConstraints = @UniqueConstraint(name = "uk_candidature_offre_etudiant",
                columnNames = {"offre_id", "etudiant_id"}))
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "offre_id", nullable = false)
    private Offre offre;

    @ManyToOne(optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Utilisateur etudiant;

    @Column(name = "lettre_motivation", nullable = false, length = 5000)
    private String lettreMotivation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCandidature statut;

    @Column(name = "date_candidature", nullable = false)
    private LocalDateTime dateCandidature;

    @Version
    private long version;

    protected Candidature() {
        // requis par JPA
    }

    public Candidature(Offre offre, Utilisateur etudiant, String lettreMotivation, LocalDateTime date) {
        this.offre = Objects.requireNonNull(offre);
        this.etudiant = Objects.requireNonNull(etudiant);
        this.lettreMotivation = Objects.requireNonNull(lettreMotivation);
        this.dateCandidature = Objects.requireNonNull(date);
        this.statut = StatutCandidature.SOUMISE;
    }

    /**
     * Change le statut en respectant les transitions autorisées.
     *
     * @return l'ancien statut
     */
    public StatutCandidature passerA(StatutCandidature cible) {
        if (!statut.peutPasserA(cible)) {
            throw new TransitionInterditeException("Passage d'une candidature de « " + statut.getLibelle()
                    + " » à « " + cible.getLibelle() + " » interdit.");
        }
        StatutCandidature ancien = statut;
        statut = cible;
        return ancien;
    }

    public boolean estActive() {
        return statut.estActif();
    }

    public Long getId() {
        return id;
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

    public LocalDateTime getDateCandidature() {
        return dateCandidature;
    }

    public long getVersion() {
        return version;
    }
}
