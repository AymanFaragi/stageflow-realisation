package fr.stageflow.application;

import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.Utilisateur;

/**
 * Le nom d'auteur qu'un lecteur peut lire dans un historique (donnees.md § 1). Un responsable ne lit jamais le nom
 * d'un étudiant (D-24), un étudiant seulement le sien (D-14). « (automatique) » s'ajoute quand il s'applique.
 */
final class AuteurAffiche {

    static final String UN_ETUDIANT = "un étudiant";

    private AuteurAffiche() {
    }

    static String nom(Utilisateur auteur, boolean automatique, Role lecteur, Long lecteurId) {
        boolean masque = auteur.getRole() == Role.ETUDIANT
                && (lecteur == Role.RESPONSABLE || (lecteur == Role.ETUDIANT && !auteur.getId().equals(lecteurId)));
        String nom = masque ? UN_ETUDIANT : auteur.getPrenom() + " " + auteur.getNom();
        return automatique ? nom + " (automatique)" : nom;
    }
}
