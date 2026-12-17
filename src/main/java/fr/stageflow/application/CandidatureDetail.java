package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.StatutCandidature;
import java.util.List;

/** Une candidature lue par l'étudiant qui l'a envoyée. */
public record CandidatureDetail(Long offreId, OffreDetail offre, StatutCandidature statut, String lettre,
        List<LigneHistoriqueCandidature> historique) {

    CandidatureDetail(Candidature candidature) {
        this(candidature.getOffre().getId(), new OffreDetail(candidature.getOffre()), candidature.getStatut(),
                candidature.getLettre(), LigneHistoriqueCandidature.de(candidature));
    }
}
