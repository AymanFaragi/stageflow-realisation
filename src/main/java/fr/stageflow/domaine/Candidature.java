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
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Candidature d'un étudiant à une offre. La lettre ne change jamais après l'envoi. */
@Entity
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Utilisateur etudiant;

    @ManyToOne(fetch = FetchType.LAZY)
    private Offre offre;

    private String lettre;

    @Enumerated(EnumType.STRING)
    private StatutCandidature statut;

    @OneToMany(mappedBy = "candidature", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<ChangementCandidature> historique = new ArrayList<>();

    protected Candidature() {
        // Requis par JPA.
    }

    /** Envoie une candidature. « precedentes » contient toutes celles de l'étudiant, de tout statut. */
    public static Candidature envoyer(Utilisateur etudiant, Offre offre, String lettre,
            Collection<Candidature> precedentes, Instant date) {
        verifierEnvoiPossible(etudiant, offre, precedentes);
        ContenuOffre.verifierTexte("lettre", lettre, LimitesCandidature.LETTRE);
        Candidature candidature = new Candidature();
        candidature.etudiant = etudiant;
        candidature.offre = offre;
        candidature.lettre = lettre;
        candidature.changerStatut(StatutCandidature.SOUMISE, etudiant, date);
        return candidature;
    }

    public static void verifierEnvoiPossible(Utilisateur etudiant, Offre offre,
            Collection<Candidature> precedentes) {
        empechement(etudiant, offre, precedentes).ifPresent(raison -> {
            throw new RegleNonRespecteeException(raison);
        });
    }

    /** Ce qui empêche l'étudiant de candidater à cette offre, ou rien s'il le peut (EF-06, RG-03). */
    public static Optional<String> empechement(Utilisateur etudiant, Offre offre,
            Collection<Candidature> precedentes) {
        String raison = null;
        if (precedentes.stream().anyMatch(candidature -> candidature.vise(offre))) {
            raison = "Vous avez déjà candidaté à cette offre.";
        } else if (!offre.getFiliere().getId().equals(etudiant.getFiliere().getId())) {
            raison = "Cette offre n’est pas destinée à votre filière.";
        } else if (offre.getStatut() == StatutOffre.POURVUE) {
            raison = "Cette offre est pourvue : elle n’accepte plus de candidature.";
        } else if (offre.getStatut() != StatutOffre.PUBLIEE) {
            raison = "Seule une offre publiée accepte des candidatures.";
        } else if (nombreActives(precedentes) >= LimitesCandidature.ACTIVES) {
            raison = "Vous avez déjà %d candidatures actives, le maximum autorisé."
                    .formatted(LimitesCandidature.ACTIVES);
        }
        return Optional.ofNullable(raison);
    }

    public static long nombreActives(Collection<Candidature> candidatures) {
        return candidatures.stream().filter(candidature -> candidature.statut.estActive()).count();
    }

    public boolean vise(Offre autreOffre) {
        return offre.getId().equals(autreOffre.getId());
    }

    /** Le tuteur commence l'étude d'une candidature soumise (EF-07). */
    public void mettreEnEtude(Utilisateur tuteur, Instant date) {
        if (!peutEtreMiseEnEtude()) {
            throw new RegleNonRespecteeException("Seule une candidature soumise peut être mise en étude.");
        }
        changerStatut(StatutCandidature.EN_ETUDE, tuteur, date);
    }

    /** Le nombre de postes ne limite pas les candidatures retenues (D-09). */
    public void retenir(Utilisateur tuteur, Instant date) {
        decider(StatutCandidature.RETENUE, "retenue", tuteur, date);
    }

    public void refuser(Utilisateur tuteur, Instant date) {
        decider(StatutCandidature.REFUSEE, "refusée", tuteur, date);
    }

    public boolean peutEtreMiseEnEtude() {
        return statut == StatutCandidature.SOUMISE;
    }

    /** Un tuteur ne retient ou ne refuse qu'une candidature en étude (D-10). */
    public boolean peutEtreDecidee() {
        return statut == StatutCandidature.EN_ETUDE;
    }

    private void decider(StatutCandidature decision, String libelle, Utilisateur tuteur, Instant date) {
        if (!peutEtreDecidee()) {
            throw new RegleNonRespecteeException("Seule une candidature en étude peut être " + libelle + ".");
        }
        changerStatut(decision, tuteur, date);
    }

    /** Seul moyen de changer le statut : la ligne d'historique est toujours écrite avec lui (RG-02). */
    private void changerStatut(StatutCandidature nouveau, Utilisateur auteur, Instant date) {
        historique.add(new ChangementCandidature(this, auteur, date, statut, nouveau));
        statut = nouveau;
    }

    public Long getId() {
        return id;
    }

    public Utilisateur getEtudiant() {
        return etudiant;
    }

    public Offre getOffre() {
        return offre;
    }

    public String getLettre() {
        return lettre;
    }

    public StatutCandidature getStatut() {
        return statut;
    }

    /** Du plus ancien changement au plus récent. */
    public List<ChangementCandidature> getHistorique() {
        return Collections.unmodifiableList(historique);
    }
}
