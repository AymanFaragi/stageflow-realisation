package fr.stageflow.application;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.RechercheOffre;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.persistance.OffreRepository;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OffreService {

    private final OffreRepository offres;

    public OffreService(OffreRepository offres) {
        this.offres = offres;
    }

    /** Les offres publiées de la filière de l'étudiant qui correspondent à la recherche, par titre. */
    @PreAuthorize("hasRole('ETUDIANT')")
    @Transactional(readOnly = true)
    public List<OffreResume> rechercher(RechercheOffre recherche, UtilisateurConnecte etudiant) {
        Comparator<Offre> parTitre = Comparator.comparing(Offre::getTitre, Collator.getInstance(Locale.FRENCH));
        return offres.findByFiliereIdAndStatut(etudiant.getFiliereId(), StatutOffre.PUBLIEE).stream()
                .filter(recherche::correspond)
                .sorted(parTitre.thenComparing(Offre::getId))
                .map(OffreResume::new)
                .toList();
    }

    /** Une offre publiée de sa filière, ou une offre pourvue à laquelle l'étudiant a candidaté (D-13). */
    @PreAuthorize("hasRole('ETUDIANT')")
    @Transactional(readOnly = true)
    public OffreDetail consulter(Long id, UtilisateurConnecte etudiant) {
        Offre offre = offres.findById(id)
                .orElseThrow(() -> new ObjetIntrouvableException("Offre inexistante : " + id));
        boolean ouverte = offre.getStatut() == StatutOffre.PUBLIEE
                || (offre.getStatut() == StatutOffre.POURVUE && offres.aRecuLaCandidatureDe(id, etudiant.getId()));
        boolean visible = ouverte && offre.getFiliere().getId().equals(etudiant.getFiliereId());
        if (!visible) {
            throw new AccessDeniedException("Offre non visible par cet étudiant");
        }
        return new OffreDetail(offre);
    }
}
