package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutCandidature;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.CandidatureRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class CandidatureEntrepriseServiceTest {

    private static final Long ID = 7L;

    private final CandidatureRepository candidatures = mock(CandidatureRepository.class);
    private final OffreRepository offres = mock(OffreRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final CandidatureEntrepriseService service =
            new CandidatureEntrepriseService(candidatures, offres, utilisateurs);

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Entreprise novatek = avecId(new Entreprise("Novatek"), 3L);
    private final Entreprise alize = avecId(new Entreprise("Alizé Conseil"), 4L);
    private final Utilisateur lina = avecId(
            new Utilisateur("lina.morel", "Lina", "Morel", "hache", Role.ETUDIANT, informatique, null), 20L);
    private final Utilisateur paul = avecId(
            new Utilisateur("paul.garnier", "Paul", "Garnier", "hache", Role.TUTEUR, null, novatek), 30L);
    private final Utilisateur marc = avecId(
            new Utilisateur("marc.dubreuil", "Marc", "Dubreuil", "hache", Role.TUTEUR, null, alize), 31L);
    private final UtilisateurConnecte sessionMarc = new UtilisateurConnecte(marc);

    static Stream<Arguments> gestes() {
        return Stream.of(
                Arguments.of("consulter", (Geste) (service, session) -> service.consulter(ID, session)),
                Arguments.of("mettre en étude", (Geste) (service, session) -> service.mettreEnEtude(ID, session)),
                Arguments.of("retenir", (Geste) (service, session) -> service.retenir(ID, session)),
                Arguments.of("refuser", (Geste) (service, session) -> service.refuser(ID, session)));
    }

    @FunctionalInterface
    interface Geste {
        void faire(CandidatureEntrepriseService service, UtilisateurConnecte session);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("gestes")
    @DisplayName("CA-05.3 – T-05.4 : une candidature absente donne « introuvable »")
    void candidatureAbsente(String nom, Geste geste) {
        when(candidatures.findAvecHistoriqueById(ID)).thenReturn(Optional.empty());
        when(candidatures.findVerrouilleeById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(executer(geste)).isInstanceOf(ObjetIntrouvableException.class);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("gestes")
    @DisplayName("CA-05.3 – T-05.4 : la candidature d'une offre d'une autre entreprise est interdite (D-11)")
    void autreEntreprise(String nom, Geste geste) {
        Candidature candidature = soumise();
        when(candidatures.findAvecHistoriqueById(ID)).thenReturn(Optional.of(candidature));
        when(candidatures.findVerrouilleeById(ID)).thenReturn(Optional.of(candidature));

        assertThatThrownBy(executer(geste)).isInstanceOf(AccessDeniedException.class);
        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
    }

    @Test
    @DisplayName("CA-05.3 – T-05.4 : lister les candidatures d'une offre absente ou d'une autre entreprise")
    void listerRefuse() {
        when(offres.findById(ID)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.lister(ID, sessionMarc)).isInstanceOf(ObjetIntrouvableException.class);

        when(offres.findById(ID)).thenReturn(Optional.of(offre()));
        assertThatThrownBy(() -> service.lister(ID, sessionMarc)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("CA-05.1 – T-05.5 : le détail d'une candidature soumise ne propose que la mise en étude")
    void proposeLaMiseEnEtude() {
        when(candidatures.findAvecHistoriqueById(ID)).thenReturn(Optional.of(soumise()));

        CandidatureEntrepriseDetail detail = service.consulter(ID, new UtilisateurConnecte(paul));

        assertThat(detail.etudiant()).isEqualTo("Lina Morel");
        assertThat(detail.etudiable()).isTrue();
        assertThat(detail.decidable()).isFalse();
    }

    private ThrowingCallable executer(Geste geste) {
        return () -> geste.faire(service, sessionMarc);
    }

    private Candidature soumise() {
        return Candidature.envoyer(lina, offre(), "Lettre", List.of(), Instant.now());
    }

    private Offre offre() {
        return avecId(new Offre(new ContenuOffre("Développeur Java", "Projet", 12, "Orléans", 1), informatique,
                novatek, StatutOffre.PUBLIEE), ID);
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
