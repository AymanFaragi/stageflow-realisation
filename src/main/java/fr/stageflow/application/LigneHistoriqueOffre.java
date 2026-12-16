package fr.stageflow.application;

import fr.stageflow.domaine.ChangementOffre;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import java.time.Instant;

/** Un changement de statut tel qu'un tuteur de l'entreprise le lit. L'ancien statut est vide à la création. */
public record LigneHistoriqueOffre(Instant dateHeure, String auteur, StatutOffre ancienStatut,
        StatutOffre nouveauStatut) {

    LigneHistoriqueOffre(ChangementOffre changement) {
        this(changement.getDateHeure(), nomComplet(changement.getAuteur()), changement.getAncienStatut(),
                changement.getNouveauStatut());
    }

    private static String nomComplet(Utilisateur auteur) {
        return auteur.getPrenom() + " " + auteur.getNom();
    }
}
