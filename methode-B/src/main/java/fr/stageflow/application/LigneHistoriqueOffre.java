package fr.stageflow.application;

import fr.stageflow.domaine.ChangementOffre;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import java.time.Instant;
import java.util.List;

/**
 * Un changement de statut tel qu'un tuteur de l'entreprise ou le responsable de la filière le lit (D-24, D-27).
 * L'ancien statut est vide à la création ; le motif n'existe que pour un refus.
 */
public record LigneHistoriqueOffre(Instant dateHeure, String auteur, StatutOffre ancienStatut,
        StatutOffre nouveauStatut, String motif) {

    LigneHistoriqueOffre(ChangementOffre changement, Role lecteur) {
        this(changement.getDateHeure(),
                AuteurAffiche.nom(changement.getAuteur(), changement.isAutomatique(), lecteur, null),
                changement.getAncienStatut(), changement.getNouveauStatut(), changement.getMotif());
    }

    /** Du plus ancien changement au plus récent. */
    static List<LigneHistoriqueOffre> de(Offre offre, Role lecteur) {
        return offre.getHistorique().stream().map(changement -> new LigneHistoriqueOffre(changement, lecteur))
                .toList();
    }
}
