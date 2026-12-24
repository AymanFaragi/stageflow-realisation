package fr.stageflow;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.repository.UtilisateurRepository;
import org.springframework.stereotype.Component;

/**
 * Accès aux données de démonstration depuis les tests d'intégration.
 */
@Component
public class DonneesTest {

    /** Mot de passe des comptes de démonstration, documenté dans le README (seule son empreinte est configurée). */
    public static final String MOT_DE_PASSE_DEMO = "Demo2026!";

    private final UtilisateurRepository utilisateurs;
    private final OffreRepository offres;
    private final CandidatureRepository candidatures;

    public DonneesTest(UtilisateurRepository utilisateurs, OffreRepository offres,
                       CandidatureRepository candidatures) {
        this.utilisateurs = utilisateurs;
        this.offres = offres;
        this.candidatures = candidatures;
    }

    public Utilisateur utilisateur(String identifiant) {
        return utilisateurs.findByIdentifiant(identifiant).orElseThrow();
    }

    public Offre offre(String titre) {
        return offres.findAll().stream().filter(o -> o.getTitre().equals(titre)).findFirst().orElseThrow();
    }

    public Candidature candidature(String identifiantEtudiant, String titreOffre) {
        return candidatures.findByOffreAndEtudiant(offre(titreOffre), utilisateur(identifiantEtudiant)).orElseThrow();
    }
}
