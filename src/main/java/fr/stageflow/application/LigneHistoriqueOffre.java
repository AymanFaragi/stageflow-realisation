package fr.stageflow.application;

import fr.stageflow.domaine.ChangementOffre;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import java.time.Instant;
import java.util.List;

/**
 * Un changement de statut tel qu'un tuteur de l'entreprise ou le responsable de la filière le lit (D-27).
 * L'ancien statut est vide à la création ; le motif n'existe que pour un refus.
 */
public record LigneHistoriqueOffre(Instant dateHeure, String auteur, StatutOffre ancienStatut,
        StatutOffre nouveauStatut, String motif) {

    LigneHistoriqueOffre(ChangementOffre changement) {
        this(changement.getDateHeure(), nomComplet(changement.getAuteur()), changement.getAncienStatut(),
                changement.getNouveauStatut(), changement.getMotif());
    }

    /** Du plus ancien changement au plus récent. */
    static List<LigneHistoriqueOffre> de(Offre offre) {
        return offre.getHistorique().stream().map(LigneHistoriqueOffre::new).toList();
    }

    private static String nomComplet(Utilisateur auteur) {
        return auteur.getPrenom() + " " + auteur.getNom();
    }
}
