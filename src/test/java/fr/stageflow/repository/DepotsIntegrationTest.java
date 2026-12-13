package fr.stageflow.repository;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Requêtes JPA et données de démonstration (EF-01, ENF-03). */
@Tag("integration")
@SpringBootTest
@Transactional
class DepotsIntegrationTest {

    @Autowired
    private OffreRepository offreRepository;
    @Autowired
    private FiliereRepository filiereRepository;
    @Autowired
    private EntrepriseRepository entrepriseRepository;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private CandidatureRepository candidatureRepository;

    private Filiere filiere(String code) {
        return filiereRepository.findByCode(code).orElseThrow();
    }

    @Test
    void donneesDeDemonstrationPourChaqueRole() {
        assertThat(filiereRepository.count()).isGreaterThanOrEqualTo(2);
        assertThat(entrepriseRepository.count()).isGreaterThanOrEqualTo(2);
        for (Role role : Role.values()) {
            assertThat(utilisateurRepository.findAll().stream().filter(u -> u.aLeRole(role)).count())
                    .as("comptes %s", role).isGreaterThanOrEqualTo(2);
        }
        assertThat(utilisateurRepository.findAll().stream().filter(u -> u.aLeRole(Role.TUTEUR))
                .map(u -> u.getEntreprise().getId()).distinct().count()).isGreaterThanOrEqualTo(2);
        assertThat(utilisateurRepository.findAll().stream().filter(u -> u.aLeRole(Role.RESPONSABLE))
                .map(u -> u.getFiliere().getId()).distinct().count()).isGreaterThanOrEqualTo(2);
        assertThat(Arrays.stream(StatutOffre.values()))
                .allSatisfy(s -> assertThat(offreRepository.findAll()).anyMatch(o -> o.getStatut() == s));
    }

    @Test
    void rechercheParMotCleEtLieuInsensibleALaCasse() {
        Filiere info = filiere("INFO");
        assertThat(offreRepository.rechercher(info, StatutOffre.PUBLIEE, "%", "%"))
                .extracting(Offre::getTitre)
                .containsExactlyInAnyOrder("Développeur Java / Spring Boot", "Développeur web front-end");
        assertThat(offreRepository.rechercher(info, StatutOffre.PUBLIEE, "%spring%", "%"))
                .extracting(Offre::getTitre).containsExactly("Développeur Java / Spring Boot");
        // mot-clé présent uniquement dans la description
        assertThat(offreRepository.rechercher(info, StatutOffre.PUBLIEE, "%accessibilité%", "%"))
                .extracting(Offre::getTitre).containsExactly("Développeur web front-end");
        assertThat(offreRepository.rechercher(info, StatutOffre.PUBLIEE, "%", "%bordeaux%"))
                .extracting(Offre::getTitre).containsExactly("Développeur web front-end");
        assertThat(offreRepository.rechercher(info, StatutOffre.PUBLIEE, "%\\%%", "%")).isEmpty();
    }

    @Test
    void compteurDesEtudiantsPlaces() {
        assertThat(candidatureRepository.compterEtudiantsPlaces(filiere("GEA"))).isEqualTo(1);
        assertThat(candidatureRepository.compterEtudiantsPlaces(filiere("INFO"))).isZero();
        assertThat(utilisateurRepository.countByRoleAndFiliere(Role.ETUDIANT, filiere("GEA"))).isEqualTo(3);
    }

    @Test
    void unicitePhysiqueDUneCandidatureParOffreEtEtudiant() {
        Offre offre = offreRepository.findAll().stream()
                .filter(o -> o.getTitre().equals("Développeur Java / Spring Boot")).findFirst().orElseThrow();
        Utilisateur alice = utilisateurRepository.findByIdentifiant("alice.martin").orElseThrow();
        Candidature doublon = new Candidature(offre, alice, "Doublon", LocalDateTime.now());
        assertThatThrownBy(() -> candidatureRepository.saveAndFlush(doublon))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
