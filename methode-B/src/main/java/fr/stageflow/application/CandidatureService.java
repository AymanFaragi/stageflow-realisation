package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.LimitesCandidature;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutCandidature;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.CandidatureRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.ReferencesCandidature;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Les candidatures vues par l'étudiant : il n'agit que sur les siennes. */
@Service
public class CandidatureService {

    private static final String ETUDIANT = "hasRole('ETUDIANT')";
    private static final String D_AUTRUI = "Candidature d'un autre étudiant";

    private final CandidatureRepository candidatures;
    private final OffreRepository offres;
    private final UtilisateurRepository utilisateurs;
    private final Clock horloge;

    /** Avec l'horloge du système. */
    public CandidatureService(CandidatureRepository candidatures, OffreRepository offres,
            UtilisateurRepository utilisateurs) {
        this(candidatures, offres, utilisateurs, Clock.systemUTC());
    }

    @Autowired
    public CandidatureService(CandidatureRepository candidatures, OffreRepository offres,
            UtilisateurRepository utilisateurs, Clock horloge) {
        this.candidatures = candidatures;
        this.offres = offres;
        this.utilisateurs = utilisateurs;
        this.horloge = horloge;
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
            throw new AccessDeniedException(D_AUTRUI);
        }
        return new CandidatureDetail(candidature);
    }

    /** Pour la page d'une offre : faut-il proposer le formulaire, et jusqu'à quel jour ? */
    @PreAuthorize(ETUDIANT)
    @Transactional(readOnly = true)
    public SituationCandidature situer(Long offreId, UtilisateurConnecte etudiant) {
        Offre offre = autoriser(offres.findById(offreId), etudiant);
        List<Candidature> siennes = candidatures.findByEtudiantId(etudiant.getId());
        Long existante = siennes.stream().filter(candidature -> candidature.vise(offre))
                .map(Candidature::getId).findFirst().orElse(null);
        return new SituationCandidature(existante,
                Candidature.empechement(trouver(utilisateurs.findById(etudiant.getId())), offre, siennes,
                        horloge.instant()).orElse(null), offre.getDateLimite());
    }

    /** Les mêmes refus que l'envoi, sans rien enregistrer : ils passent avant les erreurs de saisie. */
    @PreAuthorize(ETUDIANT)
    @Transactional(readOnly = true)
    public void verifierEnvoiPossible(Long offreId, UtilisateurConnecte etudiant) {
        Offre offre = autoriser(offres.findById(offreId), etudiant);
        Candidature.verifierEnvoiPossible(trouver(utilisateurs.findById(etudiant.getId())), offre,
                candidatures.findByEtudiantId(etudiant.getId()), horloge.instant());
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
                candidatures.findByEtudiantId(etudiant.getId()), horloge.instant())).getId();
    }

    /**
     * L'étudiant accepte sa candidature retenue (EF-08). Seuls les identifiants sont lus avant les verrous, pris dans
     * l'ordre de donnees.md § 4 : l'étudiant, l'offre, puis les candidatures concernées par id croissant. Les règles
     * sont ensuite vérifiées sur des données relues (D-16).
     */
    @PreAuthorize(ETUDIANT)
    @Transactional
    public void accepter(Long id, UtilisateurConnecte etudiant) {
        ReferencesCandidature references = trouvee(candidatures.findReferencesById(id));
        if (!references.getEtudiantId().equals(etudiant.getId())) {
            throw new AccessDeniedException(D_AUTRUI);
        }
        Long offreId = references.getOffreId();
        trouver(utilisateurs.findVerrouilleById(etudiant.getId()));
        trouvee(offres.findVerrouilleeById(offreId));
        Map<Long, Candidature> verrouillees = new HashMap<>();
        for (Long candidatureId : candidatures.findIdsAVerrouiller(id, etudiant.getId(), offreId,
                StatutCandidature.actifs()).stream().sorted().toList()) {
            verrouillees.put(candidatureId, trouvee(candidatures.findVerrouilleeById(candidatureId)));
        }
        Candidature acceptee = trouvee(Optional.ofNullable(verrouillees.get(id)));
        acceptee.accepter(candidatures.findByEtudiantId(etudiant.getId()), candidatures.findByOffreId(offreId),
                Instant.now());
    }

    /**
     * L'étudiant retire sa candidature soumise ou en étude (EF-09). La candidature est verrouillée dès sa lecture : si
     * un tuteur la retient au même instant, le retrait attend, relit et est refusé (D-16).
     */
    @PreAuthorize(ETUDIANT)
    @Transactional
    public void retirer(Long id, UtilisateurConnecte etudiant) {
        Candidature candidature = trouvee(candidatures.findVerrouilleeById(id));
        if (!candidature.getEtudiant().getId().equals(etudiant.getId())) {
            throw new AccessDeniedException(D_AUTRUI);
        }
        candidature.retirer(Instant.now());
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

    /** Le verrou est posé par la lecture : l'objet lu sert aussi à vérifier qu'il existe. */
    private static <T> T trouvee(Optional<T> lue) {
        return lue.orElseThrow(() -> new ObjetIntrouvableException("Candidature ou offre inexistante"));
    }

    private static Utilisateur trouver(Optional<Utilisateur> etudiant) {
        return etudiant.orElseThrow(() -> new ObjetIntrouvableException("Compte inexistant"));
    }
}
