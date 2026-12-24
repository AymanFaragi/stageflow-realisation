package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.ChangementCandidature;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutCandidature;
import java.time.Instant;
import java.util.List;

/** Un changement de statut d'une candidature, tel que son lecteur peut le lire. L'ancien statut est vide à l'envoi. */
public record LigneHistoriqueCandidature(Instant dateHeure, String auteur, StatutCandidature ancienStatut,
        StatutCandidature nouveauStatut) {

    LigneHistoriqueCandidature(ChangementCandidature changement, Role lecteur, Long lecteurId) {
        this(changement.getDateHeure(),
                AuteurAffiche.nom(changement.getAuteur(), changement.isAutomatique(), lecteur, lecteurId),
                changement.getAncienStatut(), changement.getNouveauStatut());
    }

    /** Du plus ancien changement au plus récent. */
    static List<LigneHistoriqueCandidature> de(Candidature candidature, Role lecteur, Long lecteurId) {
        return candidature.getHistorique().stream()
                .map(changement -> new LigneHistoriqueCandidature(changement, lecteur, lecteurId)).toList();
    }
}
