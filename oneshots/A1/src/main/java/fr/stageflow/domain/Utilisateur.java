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

import java.util.Objects;

/**
 * Utilisateur de l'application. Chaque utilisateur a un seul rôle et appartient
 * soit à une filière (étudiant, responsable), soit à une entreprise (tuteur).
 */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String identifiant;

    /** Empreinte BCrypt du mot de passe ; jamais le mot de passe lui-même. */
    @Column(name = "empreinte_mot_de_passe", nullable = false, length = 100)
    private String empreinteMotDePasse;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false, length = 80)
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

    private Utilisateur(String identifiant, String empreinteMotDePasse, String prenom, String nom,
                        Role role, Filiere filiere, Entreprise entreprise) {
        this.identifiant = Objects.requireNonNull(identifiant);
        this.empreinteMotDePasse = Objects.requireNonNull(empreinteMotDePasse);
        this.prenom = Objects.requireNonNull(prenom);
        this.nom = Objects.requireNonNull(nom);
        this.role = Objects.requireNonNull(role);
        this.filiere = filiere;
        this.entreprise = entreprise;
    }

    public static Utilisateur etudiant(String identifiant, String empreinte, String prenom, String nom,
                                       Filiere filiere) {
        return new Utilisateur(identifiant, empreinte, prenom, nom, Role.ETUDIANT,
                Objects.requireNonNull(filiere), null);
    }

    public static Utilisateur responsable(String identifiant, String empreinte, String prenom, String nom,
                                          Filiere filiere) {
        return new Utilisateur(identifiant, empreinte, prenom, nom, Role.RESPONSABLE,
                Objects.requireNonNull(filiere), null);
    }

    public static Utilisateur tuteur(String identifiant, String empreinte, String prenom, String nom,
                                     Entreprise entreprise) {
        return new Utilisateur(identifiant, empreinte, prenom, nom, Role.TUTEUR, null,
                Objects.requireNonNull(entreprise));
    }

    public boolean aLeRole(Role attendu) {
        return role == attendu;
    }

    /** Vrai si l'utilisateur appartient à la filière donnée. */
    public boolean appartientAFiliere(Filiere autre) {
        return filiere != null && autre != null && Objects.equals(filiere.getId(), autre.getId());
    }

    /** Vrai si l'utilisateur appartient à l'entreprise donnée. */
    public boolean appartientAEntreprise(Entreprise autre) {
        return entreprise != null && autre != null && Objects.equals(entreprise.getId(), autre.getId());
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
}
