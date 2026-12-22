package fr.stageflow.service;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TypeEntite;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Gestion des candidatures (EF-06 à EF-09, RG-03).
 */
@Service
@Transactional
public class CandidatureService {

    /** EF-06 : au plus 5 candidatures actives par étudiant. */
    public static final int MAX_CANDIDATURES_ACTIVES = 5;
    public static final int LETTRE_MAX = 5000;

    private static final String COMMENTAIRE_ACCEPTATION = "Retrait automatique : stage accepté pour une autre offre";
    private static final String COMMENTAIRE_POURVUE = "Refus automatique : offre pourvue";

    private final CandidatureRepository candidatures;
    private final OffreRepository offres;
    private final HistoriqueService historique;
    private final ControleAcces acces;
    private final Clock horloge;

    public CandidatureService(CandidatureRepository candidatures, OffreRepository offres,
                              HistoriqueService historique, ControleAcces acces, Clock horloge) {
        this.candidatures = candidatures;
        this.offres = offres;
        this.historique = historique;
        this.acces = acces;
        this.horloge = horloge;
    }

    // ----- Étudiant -----

    /**
     * Dépôt d'une candidature (EF-06, RG-03), possible jusqu'à la date limite de l'offre incluse.
     */
    public Candidature candidater(Utilisateur etudiant, Long offreId, String lettre) {
        acces.exigerRole(etudiant, Role.ETUDIANT);
        Offre offre = offres.findById(offreId)
                .orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable."));
        if (!offre.getFiliere().equals(etudiant.getFiliere())) {
            throw new AccesRefuseException("Cette offre ne concerne pas votre filière.");
        }
        if (offre.getStatut() != StatutOffre.PUBLIEE) {
            throw new RegleMetierException("On ne peut candidater qu'à une offre publiée.");
        }
        if (offre.estExpiree(LocalDate.now(horloge))) {
            throw new CandidaturesClosesException("La date limite de candidature de cette offre est passée : "
                    + "elle n'accepte plus de nouvelles candidatures.");
        }
        String texte = lettre == null ? "" : lettre.strip();
        if (texte.isEmpty()) {
            throw new RegleMetierException("La lettre de motivation est obligatoire.");
        }
        if (texte.length() > LETTRE_MAX) {
            throw new RegleMetierException("La lettre de motivation ne doit pas dépasser " + LETTRE_MAX + " caractères.");
        }
        if (candidatures.existsByOffreAndEtudiant(offre, etudiant)) {
            throw new RegleMetierException("Vous avez déjà candidaté à cette offre.");
        }
        if (candidatures.existsByEtudiantAndStatut(etudiant, StatutCandidature.ACCEPTEE)) {
            throw new RegleMetierException("Vous avez déjà accepté un stage.");
        }
        if (candidatures.countByEtudiantAndStatutIn(etudiant, StatutCandidature.actifs()) >= MAX_CANDIDATURES_ACTIVES) {
            throw new RegleMetierException("Vous avez déjà " + MAX_CANDIDATURES_ACTIVES
                    + " candidatures actives : retirez-en une avant de candidater à nouveau.");
        }
        Candidature candidature = candidatures.save(new Candidature(offre, etudiant, texte, Instant.now(horloge)));
        historique.tracerCandidature(candidature, null, etudiant, "Dépôt de la candidature");
        return candidature;
    }

    @Transactional(readOnly = true)
    public List<Candidature> mesCandidatures(Utilisateur etudiant) {
        acces.exigerRole(etudiant, Role.ETUDIANT);
        return candidatures.findByEtudiantOrderByDateDepotDesc(etudiant);
    }

    @Transactional(readOnly = true)
    public Candidature consulterPourEtudiant(Utilisateur etudiant, Long candidatureId) {
        Candidature candidature = charger(candidatureId);
        acces.exigerAuteurDeCandidature(etudiant, candidature);
        return candidature;
    }

    /**
     * Candidature de l'étudiant à une offre donnée, s'il en existe une.
     */
    @Transactional(readOnly = true)
    public Candidature candidatureSurOffre(Utilisateur etudiant, Offre offre) {
        acces.exigerRole(etudiant, Role.ETUDIANT);
        return candidatures.findByOffreAndEtudiant(offre, etudiant).orElse(null);
    }

    /**
     * Retrait par l'étudiant tant que la candidature n'est pas retenue (EF-09).
     */
    public Candidature retirer(Utilisateur etudiant, Long candidatureId) {
        Candidature candidature = consulterPourEtudiant(etudiant, candidatureId);
        StatutCandidature statut = candidature.getStatut();
        if (statut != StatutCandidature.SOUMISE && statut != StatutCandidature.EN_ETUDE) {
            throw new RegleMetierException("Seule une candidature soumise ou en étude peut être retirée.");
        }
        changer(candidature, StatutCandidature.RETIREE, etudiant, null);
        return candidature;
    }

    /**
     * Acceptation d'une candidature retenue (EF-08) : retrait des autres candidatures actives,
     * attribution d'un poste, offre pourvue quand tous les postes sont attribués.
     */
    public Candidature accepter(Utilisateur etudiant, Long candidatureId) {
        Candidature candidature = consulterPourEtudiant(etudiant, candidatureId);
        if (candidature.getStatut() != StatutCandidature.RETENUE) {
            throw new RegleMetierException("Seule une candidature retenue peut être acceptée.");
        }
        Offre offre = candidature.getOffre();
        if (offre.getStatut() != StatutOffre.PUBLIEE || !offre.aDesPostesLibres()) {
            throw new RegleMetierException("Tous les postes de cette offre ont déjà été attribués.");
        }
        changer(candidature, StatutCandidature.ACCEPTEE, etudiant, null);

        for (Candidature autre : candidatures.findByEtudiantAndStatutIn(etudiant, StatutCandidature.actifs())) {
            if (!autre.getId().equals(candidature.getId())) {
                changer(autre, StatutCandidature.RETIREE, etudiant, COMMENTAIRE_ACCEPTATION);
            }
        }

        StatutOffre ancienStatutOffre = offre.getStatut();
        if (offre.attribuerPoste()) {
            historique.tracerOffre(offre, ancienStatutOffre, etudiant, "Tous les postes sont attribués");
            for (Candidature restante : candidatures.findByOffreAndStatutIn(offre, StatutCandidature.actifs())) {
                changer(restante, StatutCandidature.REFUSEE, etudiant, COMMENTAIRE_POURVUE);
            }
        }
        return candidature;
    }

    // ----- Tuteur -----

    @Transactional(readOnly = true)
    public List<Candidature> candidaturesDeOffre(Utilisateur tuteur, Offre offre) {
        acces.exigerTuteurDeOffre(tuteur, offre);
        return candidatures.findByOffreOrderByDateDepotAsc(offre);
    }

    @Transactional(readOnly = true)
    public Candidature consulterPourTuteur(Utilisateur tuteur, Long candidatureId) {
        Candidature candidature = charger(candidatureId);
        acces.exigerTuteurDeOffre(tuteur, candidature.getOffre());
        return candidature;
    }

    /** EF-07 : soumise → en étude. */
    public Candidature passerEnEtude(Utilisateur tuteur, Long candidatureId) {
        return decisionTuteur(tuteur, candidatureId, StatutCandidature.SOUMISE, StatutCandidature.EN_ETUDE);
    }

    /** EF-07 : en étude → retenue. */
    public Candidature retenir(Utilisateur tuteur, Long candidatureId) {
        return decisionTuteur(tuteur, candidatureId, StatutCandidature.EN_ETUDE, StatutCandidature.RETENUE);
    }

    /** EF-07 : en étude → refusée. */
    public Candidature refuser(Utilisateur tuteur, Long candidatureId) {
        return decisionTuteur(tuteur, candidatureId, StatutCandidature.EN_ETUDE, StatutCandidature.REFUSEE);
    }

    // ----- Commun -----

    @Transactional(readOnly = true)
    public List<HistoriqueStatut> historique(Candidature candidature) {
        return historique.historique(TypeEntite.CANDIDATURE, candidature.getId());
    }

    private Candidature decisionTuteur(Utilisateur tuteur, Long candidatureId,
                                       StatutCandidature attendu, StatutCandidature cible) {
        Candidature candidature = consulterPourTuteur(tuteur, candidatureId);
        if (candidature.getStatut() != attendu) {
            throw new RegleMetierException("Action impossible : la candidature est « "
                    + candidature.getStatut().getLibelle() + " ».");
        }
        if (cible == StatutCandidature.RETENUE && candidature.getOffre().getStatut() != StatutOffre.PUBLIEE) {
            throw new RegleMetierException("L'offre n'est plus ouverte : la candidature ne peut pas être retenue.");
        }
        changer(candidature, cible, tuteur, null);
        return candidature;
    }

    private void changer(Candidature candidature, StatutCandidature cible, Utilisateur auteur, String commentaire) {
        StatutCandidature ancien = OffreService.executer(() -> candidature.changerStatut(cible));
        historique.tracerCandidature(candidature, ancien, auteur, commentaire);
    }

    private Candidature charger(Long candidatureId) {
        return candidatures.findById(candidatureId)
                .orElseThrow(() -> new RessourceIntrouvableException("Candidature introuvable."));
    }
}
