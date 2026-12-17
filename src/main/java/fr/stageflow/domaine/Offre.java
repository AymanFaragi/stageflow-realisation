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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
     * pourvue par l'acceptation d'un étudiant (RG-02).
     */
    public Offre(ContenuOffre contenu, Filiere filiere, Entreprise entreprise, StatutOffre statut) {
        remplir(contenu, filiere);
        this.entreprise = entreprise;
        this.statut = statut;
    }

    /** Crée un brouillon pour l'entreprise du tuteur. */
    public static Offre creer(ContenuOffre contenu, Filiere filiere, Utilisateur tuteur, Instant date) {
        Offre offre = new Offre(contenu, filiere, tuteur.getEntreprise(), null);
        offre.changerStatut(StatutOffre.BROUILLON, tuteur, date, null, false);
        return offre;
    }

    public void modifier(ContenuOffre contenu, Filiere nouvelleFiliere) {
        verifierModifiable();
        remplir(contenu, nouvelleFiliere);
    }

    public void soumettre(Utilisateur tuteur, Instant date) {
        if (statut != StatutOffre.BROUILLON) {
            throw new RegleNonRespecteeException("Seule une offre en brouillon peut être soumise.");
        }
        changerStatut(StatutOffre.SOUMISE, tuteur, date, null, false);
    }

    public void publier(Utilisateur responsable, Instant date) {
        verifierDecisionAttendue();
        changerStatut(StatutOffre.PUBLIEE, responsable, date, null, false);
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

    private void remplir(ContenuOffre contenu, Filiere filiereCiblee) {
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
