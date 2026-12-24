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

/**
 * Utilisateur de l'application. Un étudiant ou un responsable appartient à une filière,
 * un tuteur à une entreprise.
 */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String identifiant;

    /** Empreinte BCrypt, jamais le mot de passe en clair. */
    @Column(name = "empreinte_mdp", nullable = false, length = 100)
    private String empreinteMotDePasse;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @ManyToOne
    private Filiere filiere;

    @ManyToOne
    private Entreprise entreprise;

    protected Utilisateur() {
        // requis par JPA
    }

    private Utilisateur(String identifiant, String empreinteMotDePasse, String prenom, String nom, Role role) {
        this.identifiant = identifiant;
        this.empreinteMotDePasse = empreinteMotDePasse;
        this.prenom = prenom;
        this.nom = nom;
        this.role = role;
    }

    public static Utilisateur etudiant(String identifiant, String empreinte, String prenom, String nom, Filiere filiere) {
        Utilisateur u = new Utilisateur(identifiant, empreinte, prenom, nom, Role.ETUDIANT);
        u.filiere = filiere;
        return u;
    }

    public static Utilisateur responsable(String identifiant, String empreinte, String prenom, String nom, Filiere filiere) {
        Utilisateur u = new Utilisateur(identifiant, empreinte, prenom, nom, Role.RESPONSABLE);
        u.filiere = filiere;
        return u;
    }

    public static Utilisateur tuteur(String identifiant, String empreinte, String prenom, String nom, Entreprise entreprise) {
        Utilisateur u = new Utilisateur(identifiant, empreinte, prenom, nom, Role.TUTEUR);
        u.entreprise = entreprise;
        return u;
    }

    public boolean aLeRole(Role attendu) {
        return role == attendu;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public Long getId() {
        return id;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public String getEmpreinteMotDePasse() {
        return empreinteMotDePasse;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNom() {
        return nom;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Utilisateur autre)) {
            return false;
        }
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Utilisateur.class.hashCode();
    }
}
