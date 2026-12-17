package fr.stageflow.service;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TypeObjet;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Cycle de vie des candidatures (EF-06 à EF-09). */
@Service
@Transactional
public class CandidatureService {

    public static final int MAX_CANDIDATURES_ACTIVES = 5;
    public static final int LETTRE_MAX = 5000;

    private final CandidatureRepository candidatureRepository;
    private final OffreService offreService;
    private final HistoriqueService historiqueService;
    private final Clock horloge;

    public CandidatureService(CandidatureRepository candidatureRepository, OffreService offreService,
                              HistoriqueService historiqueService, Clock horloge) {
        this.candidatureRepository = candidatureRepository;
        this.offreService = offreService;
        this.historiqueService = historiqueService;
        this.horloge = horloge;
    }

    // ----- Étudiant -----

    /** EF-06 et RG-03 : candidature à une offre publiée de sa filière, avec lettre de motivation. */
    public Candidature candidater(Long offreId, Utilisateur etudiant, String lettre) {
        Autorisations.exigerRole(etudiant, Role.ETUDIANT);
        Offre offre = offreService.charger(offreId);
        if (!etudiant.appartientAFiliere(offre.getFiliere())) {
            throw new AccesRefuseException("Vous ne pouvez candidater qu'aux offres de votre filière.");
        }
        if (offre.getStatut() != StatutOffre.PUBLIEE) {
            throw new RegleMetierException("On ne peut candidater qu'à une offre publiée.");
        }
        if (offre.dateLimiteDepassee(LocalDate.now(horloge))) {
            throw new RegleMetierException("La date limite de candidature de cette offre est passée.");
        }
        String lettreNettoyee = lettre == null ? "" : lettre.strip();
        if (lettreNettoyee.isEmpty()) {
            throw new RegleMetierException("La lettre de motivation est obligatoire.");
        }
        if (lettreNettoyee.length() > LETTRE_MAX) {
            throw new RegleMetierException("La lettre de motivation ne doit pas dépasser "
                    + LETTRE_MAX + " caractères.");
        }
        if (candidatureRepository.existsByOffreAndEtudiant(offre, etudiant)) {
            throw new RegleMetierException("Vous avez déjà candidaté à cette offre.");
        }
        if (candidatureRepository.existsByEtudiantAndStatut(etudiant, StatutCandidature.ACCEPTEE)) {
            throw new RegleMetierException("Vous avez déjà accepté un stage.");
        }
        if (candidatureRepository.countByEtudiantAndStatutIn(etudiant, StatutCandidature.ACTIFS)
                >= MAX_CANDIDATURES_ACTIVES) {
            throw new RegleMetierException("Vous avez déjà " + MAX_CANDIDATURES_ACTIVES
                    + " candidatures actives : retirez-en une avant de candidater à nouveau.");
        }
        Candidature candidature = candidatureRepository.save(
                new Candidature(offre, etudiant, lettreNettoyee, LocalDateTime.now(horloge)));
        historiqueService.enregistrer(TypeObjet.CANDIDATURE, candidature.getId(), null,
                StatutCandidature.SOUMISE, etudiant, "Dépôt de la candidature");
        return candidature;
    }

    /** EF-09 : retrait tant que la candidature n'est pas retenue. */
    public Candidature retirer(Long candidatureId, Utilisateur etudiant) {
        Candidature candidature = charger(candidatureId);
        Autorisations.exigerAuteurDeLaCandidature(etudiant, candidature);
        StatutCandidature statut = candidature.getStatut();
        if (statut != StatutCandidature.SOUMISE && statut != StatutCandidature.EN_ETUDE) {
            throw new RegleMetierException("Seule une candidature soumise ou en étude peut être retirée.");
        }
        changerStatut(candidature, StatutCandidature.RETIREE, etudiant, null);
        return candidature;
    }

    /**
     * EF-08 : acceptation d'une candidature retenue. Les autres candidatures actives de l'étudiant
     * sont retirées, un poste lui est attribué et l'offre devient pourvue si tous ses postes le sont ;
     * les candidatures encore actives sur une offre pourvue sont alors refusées automatiquement.
     */
    public Candidature accepter(Long candidatureId, Utilisateur etudiant) {
        Candidature candidature = charger(candidatureId);
        Autorisations.exigerAuteurDeLaCandidature(etudiant, candidature);
        if (candidature.getStatut() != StatutCandidature.RETENUE) {
            throw new RegleMetierException("Seule une candidature retenue peut être acceptée.");
        }
        if (candidatureRepository.existsByEtudiantAndStatut(etudiant, StatutCandidature.ACCEPTEE)) {
            throw new RegleMetierException("Vous avez déjà accepté un stage.");
        }
        Offre offre = candidature.getOffre();
        if (offre.getStatut() != StatutOffre.PUBLIEE || offre.getPostesRestants() == 0) {
            throw new RegleMetierException("Cette offre n'a plus de poste disponible.");
        }

        offre.attribuerPoste();
        changerStatut(candidature, StatutCandidature.ACCEPTEE, etudiant, "Stage accepté");

        for (Candidature autre : candidatureRepository.findByEtudiantAndStatutIn(etudiant,
                StatutCandidature.ACTIFS)) {
            if (!Objects.equals(autre.getId(), candidature.getId())) {
                changerStatut(autre, StatutCandidature.RETIREE, etudiant,
                        "Retrait automatique : un autre stage a été accepté");
            }
        }

        if (offre.tousPostesAttribues()) {
            offreService.marquerPourvue(offre, etudiant);
            for (Candidature restante : candidatureRepository.findByOffreAndStatutIn(offre,
                    StatutCandidature.ACTIFS)) {
                changerStatut(restante, StatutCandidature.REFUSEE, etudiant,
                        "Refus automatique : l'offre est pourvue");
            }
        }
        return candidature;
    }

    @Transactional(readOnly = true)
    public List<Candidature> listerPourEtudiant(Utilisateur etudiant) {
        Autorisations.exigerRole(etudiant, Role.ETUDIANT);
        return candidatureRepository.findByEtudiantOrderByDateCandidatureDescIdDesc(etudiant);
    }

    @Transactional(readOnly = true)
    public Candidature consulterPourEtudiant(Long candidatureId, Utilisateur etudiant) {
        Candidature candidature = charger(candidatureId);
        Autorisations.exigerAuteurDeLaCandidature(etudiant, candidature);
        return candidature;
    }

    @Transactional(readOnly = true)
    public Optional<Candidature> trouverPourOffre(Offre offre, Utilisateur etudiant) {
        Autorisations.exigerRole(etudiant, Role.ETUDIANT);
        return candidatureRepository.findByOffreAndEtudiant(offre, etudiant);
    }

    @Transactional(readOnly = true)
    public long compterActives(Utilisateur etudiant) {
        Autorisations.exigerRole(etudiant, Role.ETUDIANT);
        return candidatureRepository.countByEtudiantAndStatutIn(etudiant, StatutCandidature.ACTIFS);
    }

    // ----- Tuteur -----

    /** EF-07 : soumise → en étude, puis en étude → retenue ou refusée. */
    public Candidature changerStatutParTuteur(Long candidatureId, Utilisateur tuteur, StatutCandidature cible) {
        Candidature candidature = charger(candidatureId);
        Offre offre = candidature.getOffre();
        Autorisations.exigerTuteurDeLOffre(tuteur, offre);
        boolean autorise = switch (candidature.getStatut()) {
            case SOUMISE -> cible == StatutCandidature.EN_ETUDE;
            case EN_ETUDE -> cible == StatutCandidature.RETENUE || cible == StatutCandidature.REFUSEE;
            default -> false;
        };
        if (!autorise) {
            throw new RegleMetierException("Changement de statut non autorisé : « "
                    + candidature.getStatut().getLibelle() + " » vers « "
                    + (cible == null ? "?" : cible.getLibelle()) + " ».");
        }
        if (offre.getStatut() != StatutOffre.PUBLIEE) {
            throw new RegleMetierException("L'offre n'est plus publiée : la candidature ne peut plus évoluer.");
        }
        changerStatut(candidature, cible, tuteur, null);
        return candidature;
    }

    @Transactional(readOnly = true)
    public List<Candidature> listerPourOffre(Offre offre, Utilisateur tuteur) {
        Autorisations.exigerTuteurDeLOffre(tuteur, offre);
        return candidatureRepository.findByOffreOrderByDateCandidatureAscIdAsc(offre);
    }

    @Transactional(readOnly = true)
    public Candidature consulterPourTuteur(Long candidatureId, Utilisateur tuteur) {
        Candidature candidature = charger(candidatureId);
        Autorisations.exigerTuteurDeLOffre(tuteur, candidature.getOffre());
        return candidature;
    }

    // ----- Commun -----

    @Transactional(readOnly = true)
    public List<HistoriqueStatut> historique(Candidature candidature) {
        return historiqueService.lister(TypeObjet.CANDIDATURE, candidature.getId());
    }

    private Candidature charger(Long candidatureId) {
        return candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new RessourceIntrouvableException("Candidature introuvable."));
    }

    private void changerStatut(Candidature candidature, StatutCandidature cible, Utilisateur auteur,
                               String commentaire) {
        StatutCandidature ancien = candidature.passerA(cible);
        historiqueService.enregistrer(TypeObjet.CANDIDATURE, candidature.getId(), ancien, cible, auteur,
                commentaire);
    }
}
