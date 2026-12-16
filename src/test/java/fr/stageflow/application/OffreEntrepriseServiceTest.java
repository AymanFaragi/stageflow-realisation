package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.FiliereRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class OffreEntrepriseServiceTest {

    private static final Long ID = 7L;
    private static final Long ABSENTE = 8L;
    private static final Long ID_FILIERE = 1L;
    private static final long VERSION = 3;
    private static final ContenuOffre CONTENU = new ContenuOffre("Développeur Java", "Projet", 12, "Orléans", 2);
    private static final ContenuOffre MODIFIE = new ContenuOffre("Développeur Java", "Projet", 16, "Orléans", 2);

    private final OffreRepository offres = mock(OffreRepository.class);
    private final FiliereRepository filieres = mock(FiliereRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final OffreEntrepriseService service = new OffreEntrepriseService(offres, filieres, utilisateurs);

    private final Utilisateur paul = tuteur(10L, "Paul", entreprise(1L, "Novatek"));
    private final Utilisateur marc = tuteur(11L, "Marc", entreprise(2L, "Alizé Conseil"));
    private final Filiere informatique = new Filiere("Informatique");
    private final Offre offre = Offre.creer(CONTENU, informatique, paul, Instant.now());

    @BeforeEach
    void preparer() {
        ReflectionTestUtils.setField(offre, "version", VERSION);
        when(offres.findVerrouilleeById(ID)).thenReturn(Optional.of(offre));
        when(offres.findAvecHistoriqueById(ID)).thenReturn(Optional.of(offre));
        when(filieres.findById(ID_FILIERE)).thenReturn(Optional.of(informatique));
    }

    @Test
    @DisplayName("CA-02.3 – T-02.5 : une offre absente est introuvable pour chaque action")
    void offreAbsente() {
        for (ThrowingCallable action : actions(ABSENTE, new UtilisateurConnecte(paul))) {
            assertThatThrownBy(action).isInstanceOf(ObjetIntrouvableException.class);
        }
    }

    @Test
    @DisplayName("CA-02.3 – T-02.5 : une offre d'une autre entreprise est interdite pour chaque action")
    void offreAutreEntreprise() {
        for (ThrowingCallable action : actions(ID, new UtilisateurConnecte(marc))) {
            assertThatThrownBy(action).isInstanceOf(AccessDeniedException.class);
        }
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getDureeSemaines()).isEqualTo(12);
    }

    @Test
    @DisplayName("CA-02.1 – T-02.5 : une version périmée est refusée, la version lue est acceptée")
    void versionPerimee() {
        UtilisateurConnecte tuteur = new UtilisateurConnecte(paul);

        assertThatThrownBy(() -> service.modifier(ID, VERSION - 1, MODIFIE, ID_FILIERE, tuteur))
                .isInstanceOf(VersionPerimeeException.class);
        assertThat(offre.getDureeSemaines()).isEqualTo(12);

        assertThatCode(() -> service.modifier(ID, VERSION, MODIFIE, ID_FILIERE, tuteur))
                .doesNotThrowAnyException();
        assertThat(offre.getDureeSemaines()).isEqualTo(16);
    }

    private List<ThrowingCallable> actions(Long id, UtilisateurConnecte tuteur) {
        return List.of(
                () -> service.consulter(id, tuteur),
                () -> service.lirePourModifier(id, tuteur),
                () -> service.modifier(id, VERSION, MODIFIE, ID_FILIERE, tuteur),
                () -> service.soumettre(id, tuteur));
    }

    private static Entreprise entreprise(Long id, String nom) {
        Entreprise entreprise = new Entreprise(nom);
        ReflectionTestUtils.setField(entreprise, "id", id);
        return entreprise;
    }

    private static Utilisateur tuteur(Long id, String prenom, Entreprise entreprise) {
        Utilisateur tuteur = new Utilisateur(prenom, prenom, "Nom", "hache", Role.TUTEUR, null, entreprise);
        ReflectionTestUtils.setField(tuteur, "id", id);
        return tuteur;
    }
}
