package fr.stageflow.application;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutOffre;
import java.util.List;

/** Une offre lue par un tuteur de l'entreprise. « modifiable » dit aussi si elle peut être soumise. */
public record OffreEntrepriseDetail(Long id, StatutOffre statut, String filiere, boolean modifiable,
        OffreDetail contenu, List<LigneHistoriqueOffre> historique) {

    OffreEntrepriseDetail(Offre offre) {
        this(offre.getId(), offre.getStatut(), offre.getFiliere().getNom(), offre.estModifiable(),
                new OffreDetail(offre), offre.getHistorique().stream().map(LigneHistoriqueOffre::new).toList());
    }
}
