package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutCandidature;
import java.util.List;

/**
 * Une candidature lue par un tuteur de l'entreprise. « etudiable » : elle peut être mise en étude ; « decidable » :
 * elle peut être retenue ou refusée.
 */
public record CandidatureEntrepriseDetail(Long id, Long offreId, String offre, String etudiant, String lettre,
        StatutCandidature statut, boolean etudiable, boolean decidable, List<LigneHistoriqueCandidature> historique) {

    CandidatureEntrepriseDetail(Candidature candidature) {
        this(candidature.getId(), candidature.getOffre().getId(), candidature.getOffre().getTitre(),
                CandidatureRecue.nomComplet(candidature), candidature.getLettre(), candidature.getStatut(),
                candidature.peutEtreMiseEnEtude(), candidature.peutEtreDecidee(),
                LigneHistoriqueCandidature.de(candidature, Role.TUTEUR, null));
    }
}
