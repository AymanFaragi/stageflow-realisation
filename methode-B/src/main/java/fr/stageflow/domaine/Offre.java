package fr.stageflow.domaine;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Offre de stage d'une entreprise, destinée à une filière. */
@Entity
public class Offre {

    /** Celle du constructeur de test sans date limite : lointaine et fixe. */
    private static final LocalDate DATE_LIMITE_LOINTAINE = LocalDate.of(2099, 12, 31);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    private String description;

    private int dureeSemaines;

    private String lieu;

    private int nombrePostes;

    /** Dernier jour de candidature ; vide possible en brouillon seulement (D-34). */
    private LocalDate dateLimite;

    @Enumerated(EnumType.STRING)
    private StatutOffre statut;

    @ManyToOne(fetch = FetchType.LAZY)
    private Filiere filiere;

    @ManyToOne(fetch = FetchType.LAZY)
    private Entreprise entreprise;

    @OneToMany(mappedBy = "offre", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<ChangementOffre> historique = new ArrayList<>();

    @Version
    private long version;

    protected Offre() {
        // Requis par JPA.
    }

    /**
     * Crée une offre directement dans un statut, sans historique, pour les tests seulement. Une offre devient
     * pourvue par l'acceptation d'un étudiant (RG-02). Sa date limite est lointaine et fixe : le 31/12/2099.
     */
    public Offre(ContenuOffre contenu, Filiere filiere, Entreprise entreprise, StatutOffre statut) {
        this(contenu, DATE_LIMITE_LOINTAINE, filiere, entreprise, statut);
    }

    /** Comme le précédent, avec une date limite choisie, pour les tests seulement. */
    public Offre(ContenuOffre contenu, LocalDate dateLimite, Filiere filiere, Entreprise entreprise,
            StatutOffre statut) {
        remplir(contenu, dateLimite, filiere);
        this.entreprise = entreprise;
        this.statut = statut;
    }

    /** Crée un brouillon sans date limite pour l'entreprise du tuteur (D-34). */
    public static Offre creer(ContenuOffre contenu, Filiere filiere, Utilisateur tuteur, Instant date) {
        return creer(contenu, null, filiere, tuteur, date);
    }

    /** Crée un brouillon pour l'entreprise du tuteur. La date limite peut être vide ou passée (D-34). */
    public static Offre creer(ContenuOffre contenu, LocalDate dateLimite, Filiere filiere, Utilisateur tuteur,
            Instant date) {
        Offre offre = new Offre(contenu, dateLimite, filiere, tuteur.getEntreprise(), null);
        offre.changerStatut(StatutOffre.BROUILLON, tuteur, date, null, false);
        return offre;
    }

    /** Modifie le contenu et la filière, sans toucher à la date limite. */
    public void modifier(ContenuOffre contenu, Filiere nouvelleFiliere) {
        modifier(contenu, dateLimite, nouvelleFiliere);
    }

    public void modifier(ContenuOffre contenu, LocalDate nouvelleDateLimite, Filiere nouvelleFiliere) {
        verifierModifiable();
        remplir(contenu, nouvelleDateLimite, nouvelleFiliere);
    }

    /** La date limite doit être fixée et ne pas être passée au jour de la soumission (D-34). */
    public void soumettre(Utilisateur tuteur, Instant date) {
        if (statut != StatutOffre.BROUILLON) {
            throw new RegleNonRespecteeException("Seule une offre en brouillon peut être soumise.");
        }
        if (dateLimite == null) {
            throw new RegleNonRespecteeException("Fixez une date limite de candidature avant de soumettre l’offre.");
        }
        if (dateLimitePassee(date)) {
            throw new RegleNonRespecteeException(
                    "La date limite de candidature est passée : choisissez une date à partir d’aujourd’hui.");
        }
        changerStatut(StatutOffre.SOUMISE, tuteur, date, null, false);
    }

    /** Une offre dont la date limite est passée ne peut pas être publiée, seulement refusée (D-35). */
    public void publier(Utilisateur responsable, Instant date) {
        verifierDecisionAttendue();
        if (dateLimitePassee(date)) {
            throw new RegleNonRespecteeException("La date limite de candidature de cette offre est passée : elle ne "
                    + "peut pas être publiée. Vous pouvez la refuser avec un motif.");
        }
        changerStatut(StatutOffre.PUBLIEE, responsable, date, null, false);
    }

    /** La date limite précède le jour de l'instant donné, à l'heure de Paris (D-37). Sans date : non passée. */
    public boolean dateLimitePassee(Instant instant) {
        return dateLimite != null && dateLimite.isBefore(Calendrier.jour(instant));
    }

    /** L'offre redevient un brouillon, que l'entreprise peut corriger (D-01). */
    public void refuser(String motif, Utilisateur responsable, Instant date) {
        verifierDecisionAttendue();
        ContenuOffre.verifierTexte("motif", motif, LimitesOffre.MOTIF);
        changerStatut(StatutOffre.BROUILLON, responsable, date, motif, false);
    }

    /** Le dernier poste vient d'être attribué : seule l'acceptation d'une candidature y mène (D-24). */
    void pourvoir(Utilisateur etudiant, Instant date) {
        changerStatut(StatutOffre.POURVUE, etudiant, date, null, true);
    }

    /** Le responsable ne publie ou ne refuse qu'une offre soumise (RG-01). */
    public boolean attendUneDecision() {
        return statut == StatutOffre.SOUMISE;
    }

    public void verifierDecisionAttendue() {
        if (!attendUneDecision()) {
            throw new RegleNonRespecteeException("Seule une offre soumise peut être publiée ou refusée.");
        }
    }

    /** Le contenu ne change qu'en brouillon (D-02). */
    public boolean estModifiable() {
        return statut == StatutOffre.BROUILLON;
    }

    public void verifierModifiable() {
        if (!estModifiable()) {
            throw new RegleNonRespecteeException("Seule une offre en brouillon peut être modifiée.");
        }
    }

    private void remplir(ContenuOffre contenu, LocalDate nouvelleDateLimite, Filiere filiereCiblee) {
        this.dateLimite = nouvelleDateLimite;
        this.titre = contenu.titre();
        this.description = contenu.description();
        this.dureeSemaines = contenu.dureeSemaines();
        this.lieu = contenu.lieu();
        this.nombrePostes = contenu.nombrePostes();
        this.filiere = filiereCiblee;
    }

    /** Seul moyen de changer le statut : la ligne d'historique est toujours écrite avec lui (RG-02). */
    private void changerStatut(StatutOffre nouveau, Utilisateur auteur, Instant date, String motif,
            boolean automatique) {
        historique.add(new ChangementOffre(this, auteur, date, statut, nouveau, motif, automatique));
        statut = nouveau;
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

    public LocalDate getDateLimite() {
        return dateLimite;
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

    /** Du plus ancien changement au plus récent. */
    public List<ChangementOffre> getHistorique() {
        return Collections.unmodifiableList(historique);
    }

    /** Vide si la dernière étape de l'offre n'est pas un refus. */
    public String getMotifDernierRefus() {
        return historique.isEmpty() ? null : historique.getLast().getMotif();
    }

    public long getVersion() {
        return version;
    }
}
