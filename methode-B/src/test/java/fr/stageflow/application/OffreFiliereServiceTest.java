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
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class OffreFiliereServiceTest {

    private static final Long ID = 7L;
    private static final Long ABSENTE = 8L;
    private static final String MOTIF = "Préciser les missions";

    private final OffreRepository offres = mock(OffreRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final OffreFiliereService service = new OffreFiliereService(offres, utilisateurs);

    private final Filiere informatique = filiere(1L, "Informatique");
    private final UtilisateurConnecte claire = responsable(20L, "Claire", informatique);
    private final UtilisateurConnecte yves = responsable(21L, "Yves", filiere(2L, "Gestion"));
    private final Utilisateur paul = new Utilisateur("paul", "Paul", "Garnier", "hache", Role.TUTEUR, null,
            new Entreprise("Novatek"));
    /** Depuis C-01, le brouillon a une date limite pour pouvoir être soumis (D-34). */
    private final Offre offre = Offre.creer(new ContenuOffre("Développeur Java", "Projet", 12, "Orléans", 2),
            LocalDate.of(2099, 12, 31), informatique, paul, Instant.now());

    @BeforeEach
    void preparer() {
        when(offres.findVerrouilleeById(ID)).thenReturn(Optional.of(offre));
        when(offres.findAvecHistoriqueById(ID)).thenReturn(Optional.of(offre));
    }

    @Test
    @DisplayName("CA-03.3 – T-03.5 : une offre absente est introuvable pour chaque action")
    void offreAbsente() {
        for (ThrowingCallable action : actions(ABSENTE, claire)) {
            assertThatThrownBy(action).isInstanceOf(ObjetIntrouvableException.class);
        }
    }

    @Test
    @DisplayName("CA-03.3 – T-03.5 : un brouillon de sa filière est interdit au responsable")
    void brouillonInterdit() {
        for (ThrowingCallable action : actions(ID, claire)) {
            assertThatThrownBy(action).isInstanceOf(AccessDeniedException.class);
        }
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    @Test
    @DisplayName("CA-03.3 – T-03.5 : une offre soumise à une autre filière est interdite")
    void autreFiliereInterdite() {
        offre.soumettre(paul, Instant.now());

        for (ThrowingCallable action : actions(ID, yves)) {
            assertThatThrownBy(action).isInstanceOf(AccessDeniedException.class);
        }
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        assertThatCode(() -> service.lirePourDecider(ID, claire)).doesNotThrowAnyException();
    }

    private List<ThrowingCallable> actions(Long id, UtilisateurConnecte responsable) {
        return List.of(
                () -> service.consulter(id, responsable),
                () -> service.lirePourDecider(id, responsable),
                () -> service.publier(id, responsable),
                () -> service.refuser(id, MOTIF, responsable));
    }

    private static Filiere filiere(Long id, String nom) {
        Filiere filiere = new Filiere(nom);
        ReflectionTestUtils.setField(filiere, "id", id);
        return filiere;
    }

    private static UtilisateurConnecte responsable(Long id, String prenom, Filiere filiere) {
        Utilisateur compte = new Utilisateur(prenom, prenom, "Nom", "hache", Role.RESPONSABLE, filiere, null);
        ReflectionTestUtils.setField(compte, "id", id);
        return new UtilisateurConnecte(compte);
    }
}
