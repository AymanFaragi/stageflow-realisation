package fr.stageflow.service;

import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TypeObjet;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.OffreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Gestion des offres : rédaction (EF-03), validation (EF-04) et consultation (EF-05). */
@Service
@Transactional
public class OffreService {

    public static final int MOTIF_MAX = 1000;

    private final OffreRepository offreRepository;
    private final FiliereRepository filiereRepository;
    private final CandidatureRepository candidatureRepository;
    private final HistoriqueService historiqueService;
    private final Clock horloge;

    public OffreService(OffreRepository offreRepository, FiliereRepository filiereRepository,
                        CandidatureRepository candidatureRepository, HistoriqueService historiqueService,
                        Clock horloge) {
        this.offreRepository = offreRepository;
        this.filiereRepository = filiereRepository;
        this.candidatureRepository = candidatureRepository;
        this.historiqueService = historiqueService;
        this.horloge = horloge;
    }

    // ----- Tuteur -----

    public Offre creer(Utilisateur tuteur, OffreDonnees donnees) {
        Autorisations.exigerRole(tuteur, Role.TUTEUR);
        donnees.valider();
        Offre offre = new Offre(tuteur, LocalDateTime.now(horloge));
        appliquer(offre, donnees);
        Offre enregistree = offreRepository.save(offre);
        historiqueService.enregistrer(TypeObjet.OFFRE, enregistree.getId(), null, StatutOffre.BROUILLON,
                tuteur, "Création de l'offre");
        return enregistree;
    }

    public Offre modifier(Long offreId, Utilisateur tuteur, OffreDonnees donnees) {
        Offre offre = charger(offreId);
        Autorisations.exigerTuteurDeLOffre(tuteur, offre);
        if (offre.getStatut() != StatutOffre.BROUILLON) {
            throw new RegleMetierException("Seule une offre en brouillon peut être modifiée.");
        }
        donnees.valider();
        appliquer(offre, donnees);
        return offre;
    }

    public Offre soumettre(Long offreId, Utilisateur tuteur) {
        Offre offre = charger(offreId);
        Autorisations.exigerTuteurDeLOffre(tuteur, offre);
        if (offre.getStatut() == StatutOffre.BROUILLON) {
            exigerDateLimiteValide(offre);
        }
        changerStatut(offre, StatutOffre.SOUMISE, tuteur, null);
        return offre;
    }

    /** Contrôles de la date limite à la soumission : obligatoire et pas déjà passée. */
    private void exigerDateLimiteValide(Offre offre) {
        if (offre.getDateLimite() == null) {
            throw new RegleMetierException(
                    "La date limite de candidature est obligatoire pour soumettre l'offre : modifiez l'offre pour la renseigner.");
        }
        if (offre.dateLimiteDepassee(aujourdhui())) {
            throw new RegleMetierException(
                    "La date limite de candidature est déjà passée : modifiez l'offre pour la reporter avant de la soumettre.");
        }
    }

    @Transactional(readOnly = true)
    public List<Offre> listerPourTuteur(Utilisateur tuteur) {
        Autorisations.exigerRole(tuteur, Role.TUTEUR);
        return offreRepository.findByEntrepriseOrderByDateCreationDescIdDesc(tuteur.getEntreprise());
    }

    @Transactional(readOnly = true)
    public Offre consulterPourTuteur(Long offreId, Utilisateur tuteur) {
        Offre offre = charger(offreId);
        Autorisations.exigerTuteurDeLOffre(tuteur, offre);
        return offre;
    }

    // ----- Responsable de filière -----

    public Offre publier(Long offreId, Utilisateur responsable) {
        Offre offre = charger(offreId);
        Autorisations.exigerResponsableDeLOffre(responsable, offre);
        exigerStatut(offre, StatutOffre.SOUMISE, "Seule une offre soumise peut être publiée.");
        if (offre.dateLimiteDepassee(aujourdhui())) {
            throw new RegleMetierException("La date limite de candidature de cette offre est passée : "
                    + "refusez-la avec un motif pour que le tuteur la reporte.");
        }
        changerStatut(offre, StatutOffre.PUBLIEE, responsable, null);
        offre.enregistrerRefus(null);
        return offre;
    }

    public Offre refuser(Long offreId, Utilisateur responsable, String motif) {
        Offre offre = charger(offreId);
        Autorisations.exigerResponsableDeLOffre(responsable, offre);
        String motifNettoye = motif == null ? "" : motif.strip();
        if (motifNettoye.isEmpty()) {
            throw new RegleMetierException("Le motif du refus est obligatoire.");
        }
        if (motifNettoye.length() > MOTIF_MAX) {
            throw new RegleMetierException("Le motif ne doit pas dépasser " + MOTIF_MAX + " caractères.");
        }
        exigerStatut(offre, StatutOffre.SOUMISE, "Seule une offre soumise peut être refusée.");
        changerStatut(offre, StatutOffre.BROUILLON, responsable, "Refus : " + motifNettoye);
        offre.enregistrerRefus(motifNettoye);
        return offre;
    }

    @Transactional(readOnly = true)
    public List<Offre> listerPourResponsable(Utilisateur responsable, StatutOffre statut) {
        Autorisations.exigerRole(responsable, Role.RESPONSABLE);
        Filiere filiere = responsable.getFiliere();
        return statut == null
                ? offreRepository.findByFiliereOrderByDateCreationDescIdDesc(filiere)
                : offreRepository.findByFiliereAndStatutOrderByDateCreationDescIdDesc(filiere, statut);
    }

    @Transactional(readOnly = true)
    public Offre consulterPourResponsable(Long offreId, Utilisateur responsable) {
        Offre offre = charger(offreId);
        Autorisations.exigerResponsableDeLOffre(responsable, offre);
        return offre;
    }

    // ----- Étudiant -----

    /**
     * Offres publiées de la filière de l'étudiant dont la date limite n'est pas passée,
     * filtrées par mot-clé et par lieu (EF-05).
     */
    @Transactional(readOnly = true)
    public List<Offre> rechercherPourEtudiant(Utilisateur etudiant, String motCle, String lieu) {
        Autorisations.exigerRole(etudiant, Role.ETUDIANT);
        return offreRepository.rechercher(etudiant.getFiliere(), StatutOffre.PUBLIEE,
                motifLike(motCle), motifLike(lieu), aujourdhui());
    }

    /**
     * Un étudiant consulte une offre de sa filière ouverte aux candidatures (publiée, date limite
     * non passée), ou une offre de sa filière à laquelle il a déjà candidaté (même pourvue ou close).
     */
    @Transactional(readOnly = true)
    public Offre consulterPourEtudiant(Long offreId, Utilisateur etudiant) {
        Autorisations.exigerRole(etudiant, Role.ETUDIANT);
        Offre offre = charger(offreId);
        boolean visible = etudiant.appartientAFiliere(offre.getFiliere())
                && (offre.ouverteAuxCandidatures(aujourdhui())
                || candidatureRepository.existsByOffreAndEtudiant(offre, etudiant));
        if (!visible) {
            throw new AccesRefuseException("Accès refusé.");
        }
        return offre;
    }

    // ----- Commun -----

    /** Date du jour selon l'horloge de l'application. */
    public LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }

    @Transactional(readOnly = true)
    public List<Filiere> filieres() {
        return filiereRepository.findAllByOrderByNomAsc();
    }

    @Transactional(readOnly = true)
    public List<HistoriqueStatut> historique(Offre offre) {
        return historiqueService.lister(TypeObjet.OFFRE, offre.getId());
    }

    /** Passage automatique à « pourvue » lorsque tous les postes sont attribués (EF-08). */
    void marquerPourvue(Offre offre, Utilisateur auteur) {
        changerStatut(offre, StatutOffre.POURVUE, auteur, "Automatique : tous les postes sont attribués");
    }

    Offre charger(Long offreId) {
        return offreRepository.findById(offreId)
                .orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable."));
    }

    private void appliquer(Offre offre, OffreDonnees donnees) {
        Filiere filiere = filiereRepository.findById(donnees.filiereId())
                .orElseThrow(() -> new RegleMetierException("La filière ciblée n'existe pas."));
        offre.definirContenu(donnees.titre(), donnees.description(), filiere, donnees.dureeSemaines(),
                donnees.lieu(), donnees.nombrePostes(), donnees.dateLimite());
    }

    private void changerStatut(Offre offre, StatutOffre cible, Utilisateur auteur, String commentaire) {
        StatutOffre ancien = offre.passerA(cible);
        historiqueService.enregistrer(TypeObjet.OFFRE, offre.getId(), ancien, cible, auteur, commentaire);
    }

    private static void exigerStatut(Offre offre, StatutOffre attendu, String message) {
        if (offre.getStatut() != attendu) {
            throw new RegleMetierException(message);
        }
    }

    /** Transforme une saisie libre en motif LIKE insensible à la casse, caractères spéciaux échappés. */
    static String motifLike(String saisie) {
        if (saisie == null || saisie.isBlank()) {
            return "%";
        }
        String echappe = saisie.strip().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + echappe + "%";
    }
}
