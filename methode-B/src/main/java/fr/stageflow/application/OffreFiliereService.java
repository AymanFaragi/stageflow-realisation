package fr.stageflow.application;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.text.Collator;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Les offres vues par un responsable : celles de sa filière, dès leur soumission (D-12). */
@Service
public class OffreFiliereService {

    private static final String RESPONSABLE = "hasRole('RESPONSABLE')";

    private final OffreRepository offres;
    private final UtilisateurRepository utilisateurs;
    private final Clock horloge;

    /** Avec l'horloge du système. */
    public OffreFiliereService(OffreRepository offres, UtilisateurRepository utilisateurs) {
        this(offres, utilisateurs, Clock.systemUTC());
    }

    @Autowired
    public OffreFiliereService(OffreRepository offres, UtilisateurRepository utilisateurs, Clock horloge) {
        this.offres = offres;
        this.utilisateurs = utilisateurs;
        this.horloge = horloge;
    }

    /** Les offres de la filière, sauf les brouillons : par statut, celles à décider d'abord, puis par titre. */
    @PreAuthorize(RESPONSABLE)
    @Transactional(readOnly = true)
    public List<OffreFiliereResume> lister(UtilisateurConnecte responsable) {
        return offres.findByFiliereIdAndStatutNot(responsable.getFiliereId(), StatutOffre.BROUILLON).stream()
                .sorted(Comparator.comparing(Offre::getStatut)
                        .thenComparing(Offre::getTitre, Collator.getInstance(Locale.FRENCH))
                        .thenComparing(Offre::getId))
                .map(OffreFiliereResume::new)
                .toList();
    }

    @PreAuthorize(RESPONSABLE)
    @Transactional(readOnly = true)
    public OffreFiliereDetail consulter(Long id, UtilisateurConnecte responsable) {
        return new OffreFiliereDetail(autoriser(offres.findAvecHistoriqueById(id), responsable));
    }

    /** Refuse aussi une offre qui n'attend pas de décision. */
    @PreAuthorize(RESPONSABLE)
    @Transactional(readOnly = true)
    public OffreFiliereDetail lirePourDecider(Long id, UtilisateurConnecte responsable) {
        Offre offre = autoriser(offres.findAvecHistoriqueById(id), responsable);
        offre.verifierDecisionAttendue();
        return new OffreFiliereDetail(offre);
    }

    @PreAuthorize(RESPONSABLE)
    @Transactional
    public void publier(Long id, UtilisateurConnecte responsable) {
        Offre offre = autoriser(offres.findVerrouilleeById(id), responsable);
        offre.publier(auteur(responsable), horloge.instant());
    }

    @PreAuthorize(RESPONSABLE)
    @Transactional
    public void refuser(Long id, String motif, UtilisateurConnecte responsable) {
        Offre offre = autoriser(offres.findVerrouilleeById(id), responsable);
        offre.refuser(motif, auteur(responsable), Instant.now());
    }

    private static Offre autoriser(Optional<Offre> lue, UtilisateurConnecte responsable) {
        Offre offre = lue.orElseThrow(() -> new ObjetIntrouvableException("Offre inexistante"));
        boolean visible = offre.getFiliere().getId().equals(responsable.getFiliereId())
                && offre.getStatut() != StatutOffre.BROUILLON;
        if (!visible) {
            throw new AccessDeniedException("Offre non visible par ce responsable");
        }
        return offre;
    }

    private Utilisateur auteur(UtilisateurConnecte responsable) {
        return utilisateurs.getReferenceById(responsable.getId());
    }
}
