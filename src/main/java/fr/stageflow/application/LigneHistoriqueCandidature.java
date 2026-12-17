package fr.stageflow.application;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.ChangementCandidature;
import fr.stageflow.domaine.StatutCandidature;
import java.time.Instant;
import java.util.List;

/** Un changement de statut d'une candidature. L'ancien statut est vide à l'envoi. */
public record LigneHistoriqueCandidature(Instant dateHeure, String auteur, StatutCandidature ancienStatut,
        StatutCandidature nouveauStatut) {

    LigneHistoriqueCandidature(ChangementCandidature changement) {
        this(changement.getDateHeure(),
                changement.getAuteur().getPrenom() + " " + changement.getAuteur().getNom(),
                changement.getAncienStatut(), changement.getNouveauStatut());
    }

    /** Du plus ancien changement au plus récent. */
    static List<LigneHistoriqueCandidature> de(Candidature candidature) {
        return candidature.getHistorique().stream().map(LigneHistoriqueCandidature::new).toList();
    }
}
