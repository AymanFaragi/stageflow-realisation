package fr.stageflow.domaine;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Compte d'une personne : une filière pour un étudiant ou un responsable, une entreprise pour un tuteur. */
@Entity
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String identifiant;

    private String prenom;

    private String nom;

    private String motDePasseHache;

    @Enumerated(EnumType.STRING)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    private Filiere filiere;

    @ManyToOne(fetch = FetchType.LAZY)
    private Entreprise entreprise;

    protected Utilisateur() {
        // Requis par JPA.
    }

    public Utilisateur(String identifiant, String prenom, String nom, String motDePasseHache, Role role,
            Filiere filiere, Entreprise entreprise) {
        this.identifiant = identifiant;
        this.prenom = prenom;
        this.nom = nom;
        this.motDePasseHache = motDePasseHache;
        this.role = role;
        this.filiere = filiere;
        this.entreprise = entreprise;
    }

    public Long getId() {
        return id;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNom() {
        return nom;
    }

    public String getMotDePasseHache() {
        return motDePasseHache;
    }

    public Role getRole() {
        return role;
    }

    public Filiere getFiliere() {
        return filiere;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }
}
