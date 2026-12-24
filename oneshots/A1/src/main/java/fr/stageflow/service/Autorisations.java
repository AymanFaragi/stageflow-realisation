package fr.stageflow.service;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.Utilisateur;

import java.util.Objects;

/**
 * Contrôles d'accès métier (EF-02), appelés par les services à chaque opération,
 * indépendamment des restrictions d'URL configurées dans Spring Security.
 */
final class Autorisations {

    private static final String ACCES_REFUSE = "Accès refusé.";

    private Autorisations() {
    }

    static void exigerRole(Utilisateur utilisateur, Role role) {
        if (utilisateur == null || !utilisateur.aLeRole(role)) {
            throw new AccesRefuseException(ACCES_REFUSE);
        }
    }

    /** Le tuteur doit appartenir à l'entreprise qui porte l'offre. */
    static void exigerTuteurDeLOffre(Utilisateur tuteur, Offre offre) {
        exigerRole(tuteur, Role.TUTEUR);
        if (!tuteur.appartientAEntreprise(offre.getEntreprise())) {
            throw new AccesRefuseException(ACCES_REFUSE);
        }
    }

    /** Le responsable doit être celui de la filière ciblée par l'offre. */
    static void exigerResponsableDeLOffre(Utilisateur responsable, Offre offre) {
        exigerRole(responsable, Role.RESPONSABLE);
        if (!responsable.appartientAFiliere(offre.getFiliere())) {
            throw new AccesRefuseException(ACCES_REFUSE);
        }
    }

    /** L'étudiant doit être l'auteur de la candidature. */
    static void exigerAuteurDeLaCandidature(Utilisateur etudiant, Candidature candidature) {
        exigerRole(etudiant, Role.ETUDIANT);
        if (!Objects.equals(candidature.getEtudiant().getId(), etudiant.getId())) {
            throw new AccesRefuseException(ACCES_REFUSE);
        }
    }
}
