package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.CandidatureRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Les candidatures vues par les tuteurs : chacun traite celles reçues par les offres de son entreprise (D-11). */
@Service
public class CandidatureEntrepriseService {

    private static final String TUTEUR = "hasRole('TUTEUR')";
    private static final String INTROUVABLE = "Candidature inexistante";

    private final CandidatureRepository candidatures;
    private final OffreRepository offres;
    private final UtilisateurRepository utilisateurs;

    public CandidatureEntrepriseService(CandidatureRepository candidatures, OffreRepository offres,
            UtilisateurRepository utilisateurs) {
        this.candidatures = candidatures;
        this.offres = offres;
        this.utilisateurs = utilisateurs;
    }

    /** Toutes les candidatures reçues par l'offre, de tout statut, des plus anciennes aux plus récentes. */
    @PreAuthorize(TUTEUR)
    @Transactional(readOnly = true)
    public List<CandidatureRecue> lister(Long offreId, UtilisateurConnecte tuteur) {
        Offre offre = offres.findById(offreId).orElseThrow(() -> new ObjetIntrouvableException("Offre inexistante"));
        verifierEntreprise(offre, tuteur);
        return candidatures.findAvecEtudiantByOffreIdOrderById(offreId).stream().map(CandidatureRecue::new).toList();
    }

    @PreAuthorize(TUTEUR)
    @Transactional(readOnly = true)
    public CandidatureEntrepriseDetail consulter(Long id, UtilisateurConnecte tuteur) {
        return new CandidatureEntrepriseDetail(autoriser(candidatures.findAvecHistoriqueById(id), tuteur));
    }

    @PreAuthorize(TUTEUR)
    @Transactional
    public void mettreEnEtude(Long id, UtilisateurConnecte tuteur) {
        traiter(id, tuteur, (candidature, auteur) -> candidature.mettreEnEtude(auteur, Instant.now()));
    }

    @PreAuthorize(TUTEUR)
    @Transactional
    public void retenir(Long id, UtilisateurConnecte tuteur) {
        traiter(id, tuteur, (candidature, auteur) -> candidature.retenir(auteur, Instant.now()));
    }

    @PreAuthorize(TUTEUR)
    @Transactional
    public void refuser(Long id, UtilisateurConnecte tuteur) {
        traiter(id, tuteur, (candidature, auteur) -> candidature.refuser(auteur, Instant.now()));
    }

    /** La candidature est verrouillée avant d'être lue : deux tuteurs passent l'un après l'autre (D-16). */
    private void traiter(Long id, UtilisateurConnecte tuteur, BiConsumer<Candidature, Utilisateur> action) {
        Candidature candidature = autoriser(candidatures.findVerrouilleeById(id), tuteur);
        action.accept(candidature, utilisateurs.getReferenceById(tuteur.getId()));
    }

    private static Candidature autoriser(Optional<Candidature> lue, UtilisateurConnecte tuteur) {
        Candidature candidature = lue.orElseThrow(() -> new ObjetIntrouvableException(INTROUVABLE));
        verifierEntreprise(candidature.getOffre(), tuteur);
        return candidature;
    }

    private static void verifierEntreprise(Offre offre, UtilisateurConnecte tuteur) {
        if (!offre.getEntreprise().getId().equals(tuteur.getEntrepriseId())) {
            throw new AccessDeniedException("Offre d'une autre entreprise");
        }
    }
}
