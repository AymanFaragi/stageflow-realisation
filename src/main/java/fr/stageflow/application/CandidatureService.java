package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.LimitesCandidature;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.CandidatureRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Les candidatures vues par l'étudiant : il n'agit que sur les siennes. */
@Service
public class CandidatureService {

    private static final String ETUDIANT = "hasRole('ETUDIANT')";

    private final CandidatureRepository candidatures;
    private final OffreRepository offres;
    private final UtilisateurRepository utilisateurs;

    public CandidatureService(CandidatureRepository candidatures, OffreRepository offres,
            UtilisateurRepository utilisateurs) {
        this.candidatures = candidatures;
        this.offres = offres;
        this.utilisateurs = utilisateurs;
    }

    @PreAuthorize(ETUDIANT)
    @Transactional(readOnly = true)
    public CandidaturesEtudiant lister(UtilisateurConnecte etudiant) {
        List<Candidature> siennes = candidatures.findAvecOffreByEtudiantIdOrderByIdDesc(etudiant.getId());
        return new CandidaturesEtudiant(siennes.stream().map(CandidatureResume::new).toList(),
                Candidature.nombreActives(siennes), LimitesCandidature.ACTIVES);
    }

    @PreAuthorize(ETUDIANT)
    @Transactional(readOnly = true)
    public CandidatureDetail consulter(Long id, UtilisateurConnecte etudiant) {
        Candidature candidature = candidatures.findAvecHistoriqueById(id)
                .orElseThrow(() -> new ObjetIntrouvableException("Candidature inexistante"));
        if (!candidature.getEtudiant().getId().equals(etudiant.getId())) {
            throw new AccessDeniedException("Candidature d'un autre étudiant");
        }
        return new CandidatureDetail(candidature);
    }

    /** Pour la page d'une offre : faut-il proposer le formulaire ? */
    @PreAuthorize(ETUDIANT)
    @Transactional(readOnly = true)
    public SituationCandidature situer(Long offreId, UtilisateurConnecte etudiant) {
        Offre offre = autoriser(offres.findById(offreId), etudiant);
        List<Candidature> siennes = candidatures.findByEtudiantId(etudiant.getId());
        Long existante = siennes.stream().filter(candidature -> candidature.vise(offre))
                .map(Candidature::getId).findFirst().orElse(null);
        return new SituationCandidature(existante,
                Candidature.empechement(trouver(utilisateurs.findById(etudiant.getId())), offre, siennes)
                        .orElse(null));
    }

    /** Les mêmes refus que l'envoi, sans rien enregistrer : ils passent avant les erreurs de saisie. */
    @PreAuthorize(ETUDIANT)
    @Transactional(readOnly = true)
    public void verifierEnvoiPossible(Long offreId, UtilisateurConnecte etudiant) {
        Offre offre = autoriser(offres.findById(offreId), etudiant);
        Candidature.verifierEnvoiPossible(trouver(utilisateurs.findById(etudiant.getId())), offre,
                candidatures.findByEtudiantId(etudiant.getId()));
    }

    /**
     * Envoie la candidature et renvoie son id. L'étudiant puis l'offre sont verrouillés avant de lire ses
     * candidatures : deux envois simultanés passent l'un après l'autre (D-16, I-06).
     */
    @PreAuthorize(ETUDIANT)
    @Transactional
    public Long envoyer(Long offreId, String lettre, UtilisateurConnecte etudiant) {
        Utilisateur auteur = trouver(utilisateurs.findVerrouilleById(etudiant.getId()));
        Offre offre = autoriser(offres.findVerrouilleeById(offreId), etudiant);
        return candidatures.save(Candidature.envoyer(auteur, offre, lettre,
                candidatures.findByEtudiantId(etudiant.getId()), Instant.now())).getId();
    }

    /** Une offre pourvue de la filière n'est pas interdite : le domaine explique le refus (D-26). */
    private static Offre autoriser(Optional<Offre> lue, UtilisateurConnecte etudiant) {
        Offre offre = lue.orElseThrow(() -> new ObjetIntrouvableException("Offre inexistante"));
        boolean connue = offre.getStatut() == StatutOffre.PUBLIEE || offre.getStatut() == StatutOffre.POURVUE;
        if (!connue || !offre.getFiliere().getId().equals(etudiant.getFiliereId())) {
            throw new AccessDeniedException("Offre non ouverte à cet étudiant");
        }
        return offre;
    }

    private static Utilisateur trouver(Optional<Utilisateur> etudiant) {
        return etudiant.orElseThrow(() -> new ObjetIntrouvableException("Compte inexistant"));
    }
}
