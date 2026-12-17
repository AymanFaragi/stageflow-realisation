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

    private static final String STAGE_DEJA_ACCEPTE =
            "Vous avez déjà accepté un stage : vous ne pouvez plus candidater ni accepter une autre offre.";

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
        verifierEnvoiPossible(etudiant, offre, precedentes, date);
        ContenuOffre.verifierTexte("lettre", lettre, LimitesCandidature.LETTRE);
        Candidature candidature = new Candidature();
        candidature.etudiant = etudiant;
        candidature.offre = offre;
        candidature.lettre = lettre;
        candidature.changerStatut(StatutCandidature.SOUMISE, etudiant, date, false);
        return candidature;
    }

    /** Les refus de l'envoi, au jour de l'instant donné. */
    public static void verifierEnvoiPossible(Utilisateur etudiant, Offre offre,
            Collection<Candidature> precedentes, Instant date) {
        empechement(etudiant, offre, precedentes, date).ifPresent(raison -> {
            throw new RegleNonRespecteeException(raison);
        });
    }

    /**
     * Ce qui empêche l'étudiant de candidater à cette offre au jour de l'instant donné, ou rien s'il le peut : les
     * règles qui ne dépendent pas du jour, puis la date limite (D-36).
     */
    public static Optional<String> empechement(Utilisateur etudiant, Offre offre,
            Collection<Candidature> precedentes, Instant date) {
        return empechement(etudiant, offre, precedentes).or(() -> offre.dateLimitePassee(date)
                ? Optional.of("La date limite de candidature de cette offre est passée : elle n’accepte plus de "
                        + "candidature.")
                : Optional.empty());
    }

    /** Ce qui empêche l'étudiant de candidater à cette offre, hors date limite, ou rien (EF-06, RG-03). */
    public static Optional<String> empechement(Utilisateur etudiant, Offre offre,
            Collection<Candidature> precedentes) {
        String raison = null;
        if (precedentes.stream().anyMatch(candidature -> candidature.vise(offre))) {
            raison = "Vous avez déjà candidaté à cette offre.";
        } else if (aUnStageAccepte(precedentes)) {
            raison = STAGE_DEJA_ACCEPTE;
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

    /** Nombre de candidatures acceptées : pour une offre, ses postes attribués. */
    public static long nombreAcceptees(Collection<Candidature> candidatures) {
        return candidatures.stream().filter(candidature -> candidature.statut == StatutCandidature.ACCEPTEE).count();
    }

    private static boolean aUnStageAccepte(Collection<Candidature> candidatures) {
        return nombreAcceptees(candidatures) > 0;
    }

    public boolean vise(Offre autreOffre) {
        return offre.getId().equals(autreOffre.getId());
    }

    /** Le tuteur commence l'étude d'une candidature soumise (EF-07). */
    public void mettreEnEtude(Utilisateur tuteur, Instant date) {
        if (!peutEtreMiseEnEtude()) {
            throw new RegleNonRespecteeException("Seule une candidature soumise peut être mise en étude.");
        }
        changerStatut(StatutCandidature.EN_ETUDE, tuteur, date, false);
    }

    /** Le nombre de postes ne limite pas les candidatures retenues (D-09). */
    public void retenir(Utilisateur tuteur, Instant date) {
        decider(StatutCandidature.RETENUE, "retenue", tuteur, date);
    }

    public void refuser(Utilisateur tuteur, Instant date) {
        decider(StatutCandidature.REFUSEE, "refusée", tuteur, date);
    }

    /**
     * L'étudiant accepte sa candidature retenue (EF-08). « deLEtudiant » contient toutes ses candidatures et
     * « deLOffre » toutes celles de l'offre, de tout statut, relues sous verrou. Ses autres candidatures actives sont
     * retirées (D-07) ; si c'était le dernier poste, l'offre est pourvue et ses autres candidatures actives sont
     * refusées (D-08). Ces effets portent l'étudiant comme auteur, avec la mention « automatique » (D-14).
     */
    public void accepter(Collection<Candidature> deLEtudiant, Collection<Candidature> deLOffre, Instant date) {
        verifierAcceptable(deLEtudiant, deLOffre);
        boolean dernierPoste = nombreAcceptees(deLOffre) + 1 >= offre.getNombrePostes();
        changerStatut(StatutCandidature.ACCEPTEE, etudiant, date, false);
        for (Candidature autre : autresActives(deLEtudiant)) {
            autre.changerStatut(StatutCandidature.RETIREE, etudiant, date, true);
        }
        if (dernierPoste) {
            offre.pourvoir(etudiant, date);
            for (Candidature autre : autresActives(deLOffre)) {
                autre.changerStatut(StatutCandidature.REFUSEE, etudiant, date, true);
            }
        }
    }

    /** Les refus passent dans cet ordre : stage déjà accepté, offre pourvue, candidature non retenue, offre pleine. */
    private void verifierAcceptable(Collection<Candidature> deLEtudiant, Collection<Candidature> deLOffre) {
        String raison = null;
        if (aUnStageAccepte(deLEtudiant) || statut == StatutCandidature.ACCEPTEE) {
            raison = STAGE_DEJA_ACCEPTE;
        } else if (offre.getStatut() == StatutOffre.POURVUE) {
            raison = "Cette offre est pourvue : tous ses postes sont attribués.";
        } else if (!peutEtreAcceptee()) {
            raison = "Seule une candidature retenue peut être acceptée.";
        } else if (nombreAcceptees(deLOffre) >= offre.getNombrePostes()) {
            raison = "Tous les postes de cette offre sont déjà attribués.";
        }
        if (raison != null) {
            throw new RegleNonRespecteeException(raison);
        }
    }

    private List<Candidature> autresActives(Collection<Candidature> candidatures) {
        return candidatures.stream()
                .filter(candidature -> candidature != this && candidature.statut.estActive())
                .toList();
    }

    /** L'étudiant retire sa candidature tant qu'elle n'est pas retenue (EF-09). Il en est l'auteur. */
    public void retirer(Instant date) {
        if (!peutEtreRetiree()) {
            throw new RegleNonRespecteeException("Seule une candidature soumise ou en étude peut être retirée.");
        }
        changerStatut(StatutCandidature.RETIREE, etudiant, date, false);
    }

    public boolean peutEtreRetiree() {
        return statut == StatutCandidature.SOUMISE || statut == StatutCandidature.EN_ETUDE;
    }

    /** Seul son étudiant accepte une candidature retenue. */
    public boolean peutEtreAcceptee() {
        return statut == StatutCandidature.RETENUE;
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
        changerStatut(decision, tuteur, date, false);
    }

    /** Seul moyen de changer le statut : la ligne d'historique est toujours écrite avec lui (RG-02). */
    private void changerStatut(StatutCandidature nouveau, Utilisateur auteur, Instant date, boolean automatique) {
        historique.add(new ChangementCandidature(this, auteur, date, statut, nouveau, automatique));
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
