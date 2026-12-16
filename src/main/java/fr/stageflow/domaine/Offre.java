package fr.stageflow.domaine;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;

/** Offre de stage d'une entreprise, destinée à une filière. */
@Entity
public class Offre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    private String description;

    private int dureeSemaines;

    private String lieu;

    private int nombrePostes;

    @Enumerated(EnumType.STRING)
    private StatutOffre statut;

    @ManyToOne(fetch = FetchType.LAZY)
    private Filiere filiere;

    @ManyToOne(fetch = FetchType.LAZY)
    private Entreprise entreprise;

    @Version
    private long version;

    protected Offre() {
        // Requis par JPA.
    }

    /**
     * Crée une offre directement dans un statut, pour la démonstration et les tests seulement. US-02 et US-03
     * remplaceront ce constructeur par les actions métier, qui écrivent l'historique (RG-02).
     */
    public Offre(ContenuOffre contenu, Filiere filiere, Entreprise entreprise, StatutOffre statut) {
        this.titre = contenu.titre();
        this.description = contenu.description();
        this.dureeSemaines = contenu.dureeSemaines();
        this.lieu = contenu.lieu();
        this.nombrePostes = contenu.nombrePostes();
        this.filiere = filiere;
        this.entreprise = entreprise;
        this.statut = statut;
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

    public int getDureeSemaines() {
        return dureeSemaines;
    }

    public String getLieu() {
        return lieu;
    }

    public int getNombrePostes() {
        return nombrePostes;
    }

    public StatutOffre getStatut() {
        return statut;
    }

    public Filiere getFiliere() {
        return filiere;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }
}
