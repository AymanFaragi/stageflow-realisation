package fr.stageflow.application;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.RechercheOffre;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.persistance.OffreRepository;
import java.text.Collator;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OffreService {

    private final OffreRepository offres;
    private final Clock horloge;

    /** Avec l'horloge du système. */
    public OffreService(OffreRepository offres) {
        this(offres, Clock.systemUTC());
    }

    @Autowired
    public OffreService(OffreRepository offres, Clock horloge) {
        this.offres = offres;
        this.horloge = horloge;
    }

    /**
     * Les offres publiées de la filière de l'étudiant, dont la date limite n'est pas passée (D-36), qui correspondent à
     * la recherche, par titre.
     */
    @PreAuthorize("hasRole('ETUDIANT')")
    @Transactional(readOnly = true)
    public List<OffreResume> rechercher(RechercheOffre recherche, UtilisateurConnecte etudiant) {
        Comparator<Offre> parTitre = Comparator.comparing(Offre::getTitre, Collator.getInstance(Locale.FRENCH));
        Instant maintenant = horloge.instant();
        return offres.findByFiliereIdAndStatut(etudiant.getFiliereId(), StatutOffre.PUBLIEE).stream()
                .filter(offre -> !offre.dateLimitePassee(maintenant))
                .filter(recherche::correspond)
                .sorted(parTitre.thenComparing(Offre::getId))
                .map(OffreResume::new)
                .toList();
    }

    /**
     * Une offre publiée de sa filière dont la date limite n'est pas passée ; sinon une offre publiée ou pourvue à
     * laquelle l'étudiant a candidaté (D-13, D-36).
     */
    @PreAuthorize("hasRole('ETUDIANT')")
    @Transactional(readOnly = true)
    public OffreDetail consulter(Long id, UtilisateurConnecte etudiant) {
        Offre offre = offres.findById(id)
                .orElseThrow(() -> new ObjetIntrouvableException("Offre inexistante : " + id));
        boolean connue = offre.getStatut() == StatutOffre.PUBLIEE || offre.getStatut() == StatutOffre.POURVUE;
        boolean ouverteATous = offre.getStatut() == StatutOffre.PUBLIEE && !offre.dateLimitePassee(horloge.instant());
        boolean ouverte = connue && (ouverteATous || offres.aRecuLaCandidatureDe(id, etudiant.getId()));
        boolean visible = ouverte && offre.getFiliere().getId().equals(etudiant.getFiliereId());
        if (!visible) {
            throw new AccessDeniedException("Offre non visible par cet étudiant");
        }
        return new OffreDetail(offre);
    }
}
