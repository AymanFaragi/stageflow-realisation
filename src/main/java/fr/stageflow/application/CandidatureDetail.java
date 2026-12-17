package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutCandidature;
import java.util.List;

/** Une candidature lue par l'étudiant qui l'a envoyée. « acceptable » : il peut accepter ce stage. */
public record CandidatureDetail(Long id, Long offreId, OffreDetail offre, StatutCandidature statut, String lettre,
        boolean acceptable, List<LigneHistoriqueCandidature> historique) {

    CandidatureDetail(Candidature candidature) {
        this(candidature.getId(), candidature.getOffre().getId(), new OffreDetail(candidature.getOffre()),
                candidature.getStatut(), candidature.getLettre(), candidature.peutEtreAcceptee(),
                LigneHistoriqueCandidature.de(candidature, Role.ETUDIANT, candidature.getEtudiant().getId()));
    }
}
