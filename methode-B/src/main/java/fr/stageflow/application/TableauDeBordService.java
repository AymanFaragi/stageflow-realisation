package fr.stageflow.application;

import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.TauxDePlacement;
import fr.stageflow.persistance.CandidatureRepository;
import fr.stageflow.persistance.FiliereRepository;
import fr.stageflow.persistance.NombreParStatut;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Le tableau de bord d'une filière, réservé à son responsable (EF-10, CA-08.3). */
@Service
public class TableauDeBordService {

    private final FiliereRepository filieres;
    private final OffreRepository offres;
    private final CandidatureRepository candidatures;
    private final UtilisateurRepository utilisateurs;

    public TableauDeBordService(FiliereRepository filieres, OffreRepository offres,
            CandidatureRepository candidatures, UtilisateurRepository utilisateurs) {
        this.filieres = filieres;
        this.offres = offres;
        this.candidatures = candidatures;
        this.utilisateurs = utilisateurs;
    }

    /** Filière inexistante : introuvable ; filière d'un autre responsable : interdit, avant tout comptage (D-15). */
    @PreAuthorize("hasRole('RESPONSABLE')")
    @Transactional(readOnly = true)
    public TableauDeBord consulter(Long filiereId, UtilisateurConnecte responsable) {
        Filiere filiere = filieres.findById(filiereId)
                .orElseThrow(() -> new ObjetIntrouvableException("Filière inexistante"));
        if (!filiere.getId().equals(responsable.getFiliereId())) {
            throw new AccessDeniedException("Filière d'un autre responsable");
        }
        Map<StatutOffre, Long> parStatut = new EnumMap<>(StatutOffre.class);
        for (NombreParStatut nombre : offres.compterParStatut(filiereId)) {
            parStatut.put(nombre.getStatut(), nombre.getNombre());
        }
        long etudiants = utilisateurs.countByRoleAndFiliereId(Role.ETUDIANT, filiereId);
        long places = candidatures.compterEtudiantsPlaces(filiereId);
        return new TableauDeBord(filiere.getNom(),
                parStatut.getOrDefault(StatutOffre.BROUILLON, 0L), parStatut.getOrDefault(StatutOffre.SOUMISE, 0L),
                parStatut.getOrDefault(StatutOffre.PUBLIEE, 0L), parStatut.getOrDefault(StatutOffre.POURVUE, 0L),
                candidatures.countByOffreFiliereId(filiereId), places, etudiants,
                TauxDePlacement.calculer(places, etudiants).orElse(null));
    }
}
