package fr.stageflow.application;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import java.util.List;

/** Une offre lue par le responsable de la filière. « aDecider » dit si elle peut être publiée ou refusée. */
public record OffreFiliereDetail(Long id, StatutOffre statut, boolean aDecider, OffreDetail contenu,
        List<LigneHistoriqueOffre> historique) {

    OffreFiliereDetail(Offre offre) {
        this(offre.getId(), offre.getStatut(), offre.attendUneDecision(), new OffreDetail(offre),
                LigneHistoriqueOffre.de(offre, Role.RESPONSABLE));
    }
}
