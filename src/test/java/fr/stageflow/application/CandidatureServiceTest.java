package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.stageflow.JeuDeDonnees;
import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.RegleNonRespecteeException;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.CandidatureRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class CandidatureServiceTest {

    private static final Long ID = 7L;
    private static final String LETTRE = "Ma motivation";

    private final CandidatureRepository candidatures = mock(CandidatureRepository.class);
    private final OffreRepository offres = mock(OffreRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final CandidatureService service = new CandidatureService(candidatures, offres, utilisateurs);

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Utilisateur lina = etudiant(20L, "lina.morel");
    private final Utilisateur hugo = etudiant(21L, "hugo.bernard");
    private final UtilisateurConnecte sessionLina = new UtilisateurConnecte(lina);

    @BeforeEach
    void trouverLina() {
        when(utilisateurs.findVerrouilleById(20L)).thenReturn(Optional.of(lina));
    }

    @AfterEach
    void rienNEstEnregistre() {
        verify(candidatures, never()).save(any());
    }

    @Test
    @DisplayName("CA-04.2 – T-04.6 : candidater à une offre absente donne « introuvable »")
    void offreAbsente() {
        when(offres.findVerrouilleeById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.envoyer(ID, LETTRE, sessionLina))
                .isInstanceOf(ObjetIntrouvableException.class);
    }

    @Test
    @DisplayName("CA-04.2 – T-04.6 : candidater à une offre d'une autre filière est interdit")
    void offreAutreFiliere() {
        enBase(StatutOffre.PUBLIEE, avecId(new Filiere("Gestion"), 2L));

        assertThatThrownBy(() -> service.envoyer(ID, LETTRE, sessionLina)).isInstanceOf(AccessDeniedException.class);
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, names = {"BROUILLON", "SOUMISE"})
    @DisplayName("CA-04.2 – T-04.6 : candidater à une offre de sa filière pas encore publiée est interdit")
    void offrePasEncorePubliee(StatutOffre statut) {
        enBase(statut, informatique);

        assertThatThrownBy(() -> service.envoyer(ID, LETTRE, sessionLina)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("CA-04.2 – T-04.6 : candidater à une offre pourvue de sa filière est expliqué, pas interdit (D-26)")
    void offrePourvue() {
        enBase(StatutOffre.POURVUE, informatique);

        assertThatThrownBy(() -> service.envoyer(ID, LETTRE, sessionLina))
                .isInstanceOf(RegleNonRespecteeException.class);
    }

    @Test
    @DisplayName("CA-04.3 – T-04.6 : une candidature absente est introuvable, celle d'un autre est interdite")
    void candidatureDAutrui() {
        Offre offre = enBase(StatutOffre.PUBLIEE, informatique);
        when(candidatures.findAvecHistoriqueById(1L)).thenReturn(Optional.empty());
        when(candidatures.findAvecHistoriqueById(2L)).thenReturn(
                Optional.of(Candidature.envoyer(hugo, offre, LETTRE, List.of(), Instant.now())));

        assertThatThrownBy(() -> service.consulter(1L, sessionLina)).isInstanceOf(ObjetIntrouvableException.class);
        assertThatThrownBy(() -> service.consulter(2L, sessionLina)).isInstanceOf(AccessDeniedException.class);
    }

    private Offre enBase(StatutOffre statut, Filiere filiere) {
        Offre offre = avecId(JeuDeDonnees.offre("Développeur Java", "Projet", "Orléans", statut, filiere,
                new Entreprise("Novatek")), ID);
        when(offres.findVerrouilleeById(ID)).thenReturn(Optional.of(offre));
        return offre;
    }

    private Utilisateur etudiant(Long id, String identifiant) {
        return avecId(new Utilisateur(identifiant, "Prénom", "Nom", "hache", Role.ETUDIANT, informatique, null), id);
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
