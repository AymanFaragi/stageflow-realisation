package fr.stageflow.application;

import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.FiliereRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.text.Collator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Les offres vues par les tuteurs : chacun gère toutes celles de son entreprise, et seulement celles-là (D-11). */
@Service
public class OffreEntrepriseService {

    private static final String TUTEUR = "hasRole('TUTEUR')";

    private final OffreRepository offres;
    private final FiliereRepository filieres;
    private final UtilisateurRepository utilisateurs;
    private final Clock horloge;

    /** Avec l'horloge du système. */
    public OffreEntrepriseService(OffreRepository offres, FiliereRepository filieres,
            UtilisateurRepository utilisateurs) {
        this(offres, filieres, utilisateurs, Clock.systemUTC());
    }

    @Autowired
    public OffreEntrepriseService(OffreRepository offres, FiliereRepository filieres,
            UtilisateurRepository utilisateurs, Clock horloge) {
        this.offres = offres;
        this.filieres = filieres;
        this.utilisateurs = utilisateurs;
        this.horloge = horloge;
    }

    /** Toutes les offres de l'entreprise du tuteur, par titre. */
    @PreAuthorize(TUTEUR)
    @Transactional(readOnly = true)
    public List<OffreEntrepriseResume> lister(UtilisateurConnecte tuteur) {
        Comparator<Offre> parTitre = Comparator.comparing(Offre::getTitre, Collator.getInstance(Locale.FRENCH));
        return offres.findByEntrepriseId(tuteur.getEntrepriseId()).stream()
                .sorted(parTitre.thenComparing(Offre::getId))
                .map(OffreEntrepriseResume::new)
                .toList();
    }

    /** Les filières qu'une offre peut cibler, par nom. */
    @PreAuthorize(TUTEUR)
    @Transactional(readOnly = true)
    public List<FiliereChoix> listerFilieres() {
        return filieres.findAll().stream()
                .map(FiliereChoix::new)
                .sorted(Comparator.comparing(FiliereChoix::nom, Collator.getInstance(Locale.FRENCH)))
                .toList();
    }

    @PreAuthorize(TUTEUR)
    @Transactional(readOnly = true)
    public OffreEntrepriseDetail consulter(Long id, UtilisateurConnecte tuteur) {
        Offre offre = autoriser(offres.findAvecHistoriqueById(id), tuteur);
        return new OffreEntrepriseDetail(offre, offres.compterPostesAttribues(id));
    }

    /** Refuse aussi une offre qui n'est plus en brouillon. */
    @PreAuthorize(TUTEUR)
    @Transactional(readOnly = true)
    public OffreAModifier lirePourModifier(Long id, UtilisateurConnecte tuteur) {
        Offre offre = autoriser(offres.findAvecHistoriqueById(id), tuteur);
        offre.verifierModifiable();
        return new OffreAModifier(offre);
    }

    /** Enregistre un brouillon et renvoie son id. La date limite peut être vide ou passée (D-34). */
    @PreAuthorize(TUTEUR)
    @Transactional
    public Long creer(ContenuOffre contenu, LocalDate dateLimite, Long filiereId, UtilisateurConnecte tuteur) {
        return offres.save(Offre.creer(contenu, dateLimite, filiere(filiereId), auteur(tuteur), horloge.instant()))
                .getId();
    }

    /** Comme la modification complète, sans toucher à la date limite. */
    @PreAuthorize(TUTEUR)
    @Transactional
    public void modifier(Long id, long version, ContenuOffre contenu, Long filiereId, UtilisateurConnecte tuteur) {
        brouillonAModifier(id, version, tuteur).modifier(contenu, filiere(filiereId));
    }

    /** La version est celle que le tuteur a lue avant de modifier le brouillon. */
    @PreAuthorize(TUTEUR)
    @Transactional
    public void modifier(Long id, long version, ContenuOffre contenu, LocalDate dateLimite, Long filiereId,
            UtilisateurConnecte tuteur) {
        brouillonAModifier(id, version, tuteur).modifier(contenu, dateLimite, filiere(filiereId));
    }

    @PreAuthorize(TUTEUR)
    @Transactional
    public void soumettre(Long id, UtilisateurConnecte tuteur) {
        Offre offre = autoriser(offres.findVerrouilleeById(id), tuteur);
        offre.soumettre(auteur(tuteur), horloge.instant());
    }

    private Offre brouillonAModifier(Long id, long version, UtilisateurConnecte tuteur) {
        Offre offre = autoriser(offres.findVerrouilleeById(id), tuteur);
        offre.verifierModifiable();
        if (offre.getVersion() != version) {
            throw new VersionPerimeeException("Offre modifiée depuis sa lecture : " + id);
        }
        return offre;
    }

    private static Offre autoriser(Optional<Offre> lue, UtilisateurConnecte tuteur) {
        Offre offre = lue.orElseThrow(() -> new ObjetIntrouvableException("Offre inexistante"));
        if (!offre.getEntreprise().getId().equals(tuteur.getEntrepriseId())) {
            throw new AccessDeniedException("Offre d'une autre entreprise");
        }
        return offre;
    }

    private Filiere filiere(Long id) {
        return filieres.findById(id).orElseThrow(() -> new ObjetIntrouvableException("Filière inexistante"));
    }

    private Utilisateur auteur(UtilisateurConnecte tuteur) {
        return utilisateurs.getReferenceById(tuteur.getId());
    }
}
