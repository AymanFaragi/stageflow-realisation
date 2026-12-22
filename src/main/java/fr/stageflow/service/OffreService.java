package fr.stageflow.service;

import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TransitionInterditeException;
import fr.stageflow.domain.TypeEntite;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.OffreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Gestion des offres : création, soumission, validation et consultation (EF-03 à EF-05).
 */
@Service
@Transactional
public class OffreService {

    public static final int DUREE_MAX_SEMAINES = 52;
    public static final int POSTES_MAX = 50;

    private final OffreRepository offres;
    private final FiliereRepository filieres;
    private final HistoriqueService historique;
    private final ControleAcces acces;
    private final Clock horloge;

    public OffreService(OffreRepository offres, FiliereRepository filieres, HistoriqueService historique,
                        ControleAcces acces, Clock horloge) {
        this.offres = offres;
        this.filieres = filieres;
        this.historique = historique;
        this.acces = acces;
        this.horloge = horloge;
    }

    // ----- Tuteur -----

    @Transactional(readOnly = true)
    public List<Offre> listerPourTuteur(Utilisateur tuteur) {
        acces.exigerRole(tuteur, Role.TUTEUR);
        return offres.findByEntrepriseOrderByDateCreationDesc(tuteur.getEntreprise());
    }

    @Transactional(readOnly = true)
    public Offre consulterPourTuteur(Utilisateur tuteur, Long offreId) {
        Offre offre = charger(offreId);
        acces.exigerTuteurDeOffre(tuteur, offre);
        return offre;
    }

    public Offre creer(Utilisateur tuteur, DonneesOffre donnees) {
        acces.exigerRole(tuteur, Role.TUTEUR);
        Offre offre = new Offre(tuteur, Instant.now(horloge));
        appliquer(offre, donnees);
        Offre enregistree = offres.save(offre);
        historique.tracerOffre(enregistree, null, tuteur, "Création");
        return enregistree;
    }

    public Offre modifier(Utilisateur tuteur, Long offreId, DonneesOffre donnees) {
        Offre offre = consulterPourTuteur(tuteur, offreId);
        appliquer(offre, donnees);
        return offre;
    }

    public Offre soumettre(Utilisateur tuteur, Long offreId) {
        Offre offre = consulterPourTuteur(tuteur, offreId);
        StatutOffre ancien = executer(() -> offre.soumettre(aujourdhui()));
        historique.tracerOffre(offre, ancien, tuteur, null);
        return offre;
    }

    // ----- Responsable de filière -----

    @Transactional(readOnly = true)
    public List<Offre> listerPourResponsable(Utilisateur responsable) {
        acces.exigerRole(responsable, Role.RESPONSABLE);
        return offres.findByFiliereOrderByDateCreationDesc(responsable.getFiliere());
    }

    @Transactional(readOnly = true)
    public Offre consulterPourResponsable(Utilisateur responsable, Long offreId) {
        Offre offre = charger(offreId);
        acces.exigerResponsableDeOffre(responsable, offre);
        return offre;
    }

    public Offre publier(Utilisateur responsable, Long offreId) {
        Offre offre = consulterPourResponsable(responsable, offreId);
        StatutOffre ancien = executer(() -> offre.publier(aujourdhui()));
        historique.tracerOffre(offre, ancien, responsable, null);
        return offre;
    }

    public Offre refuser(Utilisateur responsable, Long offreId, String motif) {
        Offre offre = consulterPourResponsable(responsable, offreId);
        String motifNettoye = motif == null ? "" : motif.strip();
        if (motifNettoye.isEmpty()) {
            throw new RegleMetierException("Le motif du refus est obligatoire.");
        }
        if (motifNettoye.length() > 1000) {
            throw new RegleMetierException("Le motif du refus ne doit pas dépasser 1000 caractères.");
        }
        StatutOffre ancien = executer(() -> offre.refuser(motifNettoye));
        historique.tracerOffre(offre, ancien, responsable, motifNettoye);
        return offre;
    }

    // ----- Étudiant -----

    /**
     * Offres publiées de la filière de l'étudiant dont la date limite de candidature n'est pas passée,
     * filtrées par mot-clé et par lieu (EF-05).
     */
    @Transactional(readOnly = true)
    public List<Offre> rechercherPourEtudiant(Utilisateur etudiant, String motCle, String lieu) {
        acces.exigerRole(etudiant, Role.ETUDIANT);
        return offres.rechercher(etudiant.getFiliere(), StatutOffre.PUBLIEE, normaliser(motCle), normaliser(lieu),
                aujourdhui());
    }

    @Transactional(readOnly = true)
    public Offre consulterPourEtudiant(Utilisateur etudiant, Long offreId) {
        Offre offre = charger(offreId);
        acces.exigerOffreVisibleParEtudiant(etudiant, offre, aujourdhui());
        return offre;
    }

    // ----- Commun -----

    @Transactional(readOnly = true)
    public List<HistoriqueStatut> historique(Offre offre) {
        return historique.historique(TypeEntite.OFFRE, offre.getId());
    }

    @Transactional(readOnly = true)
    public List<Filiere> filieres() {
        return filieres.findAllByOrderByNomAsc();
    }

    /** Date du jour selon l'horloge de l'application (fuseau du serveur). */
    public LocalDate aujourdhui() {
        return LocalDate.now(horloge);
    }

    private Offre charger(Long offreId) {
        return offres.findById(offreId)
                .orElseThrow(() -> new RessourceIntrouvableException("Offre introuvable."));
    }

    private void appliquer(Offre offre, DonneesOffre d) {
        String titre = obligatoire(d.titre(), "Le titre", 150);
        String description = obligatoire(d.description(), "La description", 4000);
        String lieu = obligatoire(d.lieu(), "Le lieu", 120);
        if (d.filiereId() == null) {
            throw new RegleMetierException("La filière ciblée est obligatoire.");
        }
        Filiere filiere = filieres.findById(d.filiereId())
                .orElseThrow(() -> new RegleMetierException("La filière ciblée est inconnue."));
        int duree = borne(d.dureeSemaines(), "La durée", DUREE_MAX_SEMAINES);
        int postes = borne(d.nombrePostes(), "Le nombre de postes", POSTES_MAX);
        executer(() -> {
            offre.modifier(titre, description, filiere, duree, lieu, postes, d.dateLimite());
            return null;
        });
    }

    private static String obligatoire(String valeur, String champ, int longueurMax) {
        String v = valeur == null ? "" : valeur.strip();
        if (v.isEmpty()) {
            throw new RegleMetierException(champ + " est obligatoire.");
        }
        if (v.length() > longueurMax) {
            throw new RegleMetierException(champ + " ne doit pas dépasser " + longueurMax + " caractères.");
        }
        return v;
    }

    private static int borne(Integer valeur, String champ, int max) {
        if (valeur == null || valeur < 1 || valeur > max) {
            throw new RegleMetierException(champ + " doit être un nombre entier entre 1 et " + max + ".");
        }
        return valeur;
    }

    static String normaliser(String critere) {
        if (critere == null) {
            return "";
        }
        return critere.strip().toLowerCase(Locale.ROOT)
                .replace("\\", "")
                .replace("%", "")
                .replace("_", "");
    }

    /**
     * Exécute une transition du domaine en traduisant un refus en erreur métier lisible.
     */
    static <T> T executer(Supplier<T> transition) {
        try {
            return transition.get();
        } catch (TransitionInterditeException e) {
            throw new RegleMetierException(e.getMessage());
        }
    }
}
