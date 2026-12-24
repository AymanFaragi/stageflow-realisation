package fr.stageflow.service;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Vérifications d'autorisation au niveau des objets métier (EF-02, ENF-01).
 * Elles complètent les règles par URL de Spring Security et sont appelées par
 * les services à chaque requête.
 */
@Component
public class ControleAcces {

    private static final String REFUS = "Accès refusé.";

    public void exigerRole(Utilisateur acteur, Role role) {
        if (acteur == null || !acteur.aLeRole(role)) {
            throw new AccesRefuseException(REFUS);
        }
    }

    /** Un tuteur n'accède qu'aux offres de son entreprise. */
    public void exigerTuteurDeOffre(Utilisateur acteur, Offre offre) {
        exigerRole(acteur, Role.TUTEUR);
        if (!offre.getEntreprise().equals(acteur.getEntreprise())) {
            throw new AccesRefuseException(REFUS);
        }
    }

    /** Un responsable n'accède qu'aux offres de sa filière. */
    public void exigerResponsableDeOffre(Utilisateur acteur, Offre offre) {
        exigerRole(acteur, Role.RESPONSABLE);
        if (!offre.getFiliere().equals(acteur.getFiliere())) {
            throw new AccesRefuseException(REFUS);
        }
    }

    /** Un étudiant ne voit que les offres publiées de sa filière dont la date limite n'est pas passée. */
    public void exigerOffreVisibleParEtudiant(Utilisateur acteur, Offre offre, LocalDate aujourdhui) {
        exigerRole(acteur, Role.ETUDIANT);
        if (offre.getStatut() != StatutOffre.PUBLIEE || offre.estExpiree(aujourdhui)
                || !offre.getFiliere().equals(acteur.getFiliere())) {
            throw new AccesRefuseException(REFUS);
        }
    }

    /** Un étudiant n'accède qu'à ses propres candidatures. */
    public void exigerAuteurDeCandidature(Utilisateur acteur, Candidature candidature) {
        exigerRole(acteur, Role.ETUDIANT);
        if (!candidature.getEtudiant().equals(acteur)) {
            throw new AccesRefuseException(REFUS);
        }
    }
}
