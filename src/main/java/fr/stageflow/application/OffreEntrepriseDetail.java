package fr.stageflow.application;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import java.util.List;

/**
 * Une offre lue par un tuteur de l'entreprise. « modifiable » dit aussi si elle peut être soumise.
 * Le motif est celui du dernier refus d'un brouillon, sinon il est vide.
 */
public record OffreEntrepriseDetail(Long id, StatutOffre statut, String filiere, boolean modifiable,
        String motifRefus, long postesAttribues, OffreDetail contenu, List<LigneHistoriqueOffre> historique) {

    OffreEntrepriseDetail(Offre offre, long postesAttribues) {
        this(offre.getId(), offre.getStatut(), offre.getFiliere().getNom(), offre.estModifiable(),
                offre.getMotifDernierRefus(), postesAttribues, new OffreDetail(offre),
                LigneHistoriqueOffre.de(offre, Role.TUTEUR));
    }
}
