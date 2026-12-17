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
import jakarta.persistence.Version;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/** Offre de stage publiée par une entreprise à destination d'une filière. */
@Entity
@Table(name = "offre")
public class Offre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 5000)
    private String description;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Filiere filiere;

    @Column(name = "duree_semaines", nullable = false)
    private int dureeSemaines;

    @Column(nullable = false, length = 120)
    private String lieu;

    @Column(name = "nombre_postes", nullable = false)
    private int nombrePostes;

    /**
     * Date limite de candidature, incluse. Obligatoire pour soumettre l'offre ; elle peut être vide
     * sur un brouillon (et sur des offres créées avant l'introduction de cette donnée).
     */
    @Column(name = "date_limite")
    private LocalDate dateLimite;

    @Column(name = "postes_attribues", nullable = false)
    private int postesAttribues;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutOffre statut;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Entreprise entreprise;

    @ManyToOne(optional = false)
    @JoinColumn(name = "createur_id", nullable = false)
    private Utilisateur createur;

    @Column(name = "dernier_motif_refus", length = 1000)
    private String dernierMotifRefus;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Version
    private long version;

    protected Offre() {
        // requis par JPA
    }

    public Offre(Utilisateur createur, LocalDateTime dateCreation) {
        this.createur = Objects.requireNonNull(createur);
        this.entreprise = Objects.requireNonNull(createur.getEntreprise());
        this.dateCreation = Objects.requireNonNull(dateCreation);
        this.statut = StatutOffre.BROUILLON;
    }

    /** Met à jour le contenu de l'offre ; seule une offre en brouillon est modifiable. */
    public void definirContenu(String titre, String description, Filiere filiere, int dureeSemaines,
                               String lieu, int nombrePostes, LocalDate dateLimite) {
        if (statut != StatutOffre.BROUILLON) {
            throw new TransitionInterditeException("Seule une offre en brouillon peut être modifiée.");
        }
        this.titre = titre;
        this.description = description;
        this.filiere = Objects.requireNonNull(filiere);
        this.dureeSemaines = dureeSemaines;
        this.lieu = lieu;
        this.nombrePostes = nombrePostes;
        this.dateLimite = dateLimite;
    }

    /** Vrai lorsque la date limite est renseignée et que le jour donné est postérieur à celle-ci. */
    public boolean dateLimiteDepassee(LocalDate aujourdhui) {
        return dateLimite != null && aujourdhui.isAfter(dateLimite);
    }

    /** Une offre accepte de nouvelles candidatures si elle est publiée et que sa date limite n'est pas passée. */
    public boolean ouverteAuxCandidatures(LocalDate aujourdhui) {
        return statut == StatutOffre.PUBLIEE && !dateLimiteDepassee(aujourdhui);
    }

    /**
     * Change le statut en respectant le cycle de vie.
     *
     * @return l'ancien statut
     */
    public StatutOffre passerA(StatutOffre cible) {
        if (!statut.peutPasserA(cible)) {
            throw new TransitionInterditeException("Passage d'une offre de « " + statut.getLibelle()
                    + " » à « " + cible.getLibelle() + " » interdit.");
        }
        StatutOffre ancien = statut;
        statut = cible;
        return ancien;
    }

    public void enregistrerRefus(String motif) {
        this.dernierMotifRefus = motif;
    }

    /** Attribue un poste ; l'offre doit être publiée et disposer d'un poste libre. */
    public void attribuerPoste() {
        if (statut != StatutOffre.PUBLIEE) {
            throw new TransitionInterditeException("Un poste ne peut être attribué que sur une offre publiée.");
        }
        if (getPostesRestants() <= 0) {
            throw new TransitionInterditeException("Tous les postes de cette offre sont déjà attribués.");
        }
        postesAttribues++;
    }

    public boolean tousPostesAttribues() {
        return postesAttribues >= nombrePostes;
    }

    public int getPostesRestants() {
        return Math.max(0, nombrePostes - postesAttribues);
    }

    public Long getId() {
        return id;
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

    public LocalDate getDateLimite() {
        return dateLimite;
    }

    public int getPostesAttribues() {
        return postesAttribues;
    }

    public StatutOffre getStatut() {
        return statut;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public Utilisateur getCreateur() {
        return createur;
    }

    public String getDernierMotifRefus() {
        return dernierMotifRefus;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public long getVersion() {
        return version;
    }
}
