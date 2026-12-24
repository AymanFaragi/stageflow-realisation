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
import jakarta.persistence.Version;

import java.time.Instant;

/**
 * Offre de stage publiée par un tuteur pour une filière.
 */
@Entity
@Table(name = "offre")
public class Offre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Verrouillage optimiste : évite d'attribuer plus de postes que prévu en cas d'accès concurrents. */
    @Version
    private long version;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String description;

    @ManyToOne(optional = false)
    private Filiere filiere;

    @Column(name = "duree_semaines", nullable = false)
    private int dureeSemaines;

    @Column(nullable = false, length = 120)
    private String lieu;

    @Column(name = "nombre_postes", nullable = false)
    private int nombrePostes;

    @Column(name = "postes_attribues", nullable = false)
    private int postesAttribues;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutOffre statut;

    @Column(name = "motif_refus", length = 1000)
    private String motifRefus;

    @ManyToOne(optional = false)
    private Entreprise entreprise;

    @ManyToOne(optional = false)
    private Utilisateur auteur;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    protected Offre() {
        // requis par JPA
    }

    public Offre(Utilisateur auteur, Instant dateCreation) {
        this.auteur = auteur;
        this.entreprise = auteur.getEntreprise();
        this.dateCreation = dateCreation;
        this.statut = StatutOffre.BROUILLON;
    }

    /**
     * Met à jour le contenu de l'offre ; seule une offre en brouillon est modifiable.
     */
    public void modifier(String titre, String description, Filiere filiere, int dureeSemaines,
                         String lieu, int nombrePostes) {
        if (statut != StatutOffre.BROUILLON) {
            throw new TransitionInterditeException("Seule une offre en brouillon peut être modifiée.");
        }
        this.titre = titre;
        this.description = description;
        this.filiere = filiere;
        this.dureeSemaines = dureeSemaines;
        this.lieu = lieu;
        this.nombrePostes = nombrePostes;
    }

    /**
     * Change le statut en respectant le cycle de vie.
     *
     * @return l'ancien statut
     */
    public StatutOffre changerStatut(StatutOffre cible) {
        if (!statut.peutPasserA(cible)) {
            throw new TransitionInterditeException(
                    "Passage de l'offre de « " + statut.getLibelle() + " » à « "
                            + (cible == null ? "?" : cible.getLibelle()) + " » interdit.");
        }
        StatutOffre ancien = statut;
        statut = cible;
        return ancien;
    }

    /**
     * Refus par le responsable : l'offre revient en brouillon avec un motif (EF-04).
     */
    public StatutOffre refuser(String motif) {
        if (statut != StatutOffre.SOUMISE) {
            throw new TransitionInterditeException("Seule une offre soumise peut être refusée.");
        }
        StatutOffre ancien = changerStatut(StatutOffre.BROUILLON);
        this.motifRefus = motif;
        return ancien;
    }

    /**
     * Soumission par le tuteur ; efface un éventuel motif de refus précédent.
     */
    public StatutOffre soumettre() {
        StatutOffre ancien = changerStatut(StatutOffre.SOUMISE);
        this.motifRefus = null;
        return ancien;
    }

    public boolean aDesPostesLibres() {
        return postesAttribues < nombrePostes;
    }

    /**
     * Attribue un poste ; l'offre devient pourvue quand tous les postes sont attribués (EF-08).
     *
     * @return true si l'offre vient de devenir pourvue
     */
    public boolean attribuerPoste() {
        if (statut != StatutOffre.PUBLIEE || !aDesPostesLibres()) {
            throw new TransitionInterditeException("Plus aucun poste n'est disponible pour cette offre.");
        }
        postesAttribues++;
        if (!aDesPostesLibres()) {
            changerStatut(StatutOffre.POURVUE);
            return true;
        }
        return false;
    }

    public int getPostesRestants() {
        return nombrePostes - postesAttribues;
    }

    public Long getId() {
        return id;
    }

    public long getVersion() {
        return version;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public Filiere getFiliere() {
        return filiere;
    }

    public int getDureeSemaines() {
        return dureeSemaines;
    }

    public String getLieu() {
        return lieu;
    }

    public int getNombrePostes() {
        return nombrePostes;
    }

    public int getPostesAttribues() {
        return postesAttribues;
    }

    public StatutOffre getStatut() {
        return statut;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }
}
