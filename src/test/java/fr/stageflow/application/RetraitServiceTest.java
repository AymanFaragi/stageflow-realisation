package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class RetraitServiceTest {

    private static final Long CANDIDATURE = 5L;

    private final CandidatureRepository candidatures = mock(CandidatureRepository.class);
    private final OffreRepository offres = mock(OffreRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final CandidatureService service = new CandidatureService(candidatures, offres, utilisateurs);

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Entreprise novatek = avecId(new Entreprise("Novatek"), 3L);
    private final Utilisateur lina = etudiant(20L, "lina.morel");
    private final Utilisateur hugo = etudiant(21L, "hugo.bernard");
    private final UtilisateurConnecte sessionLina = new UtilisateurConnecte(lina);

    @Test
    @DisplayName("CA-07.2 – T-07.4 : retirer une candidature absente donne « introuvable »")
    void candidatureAbsente() {
        when(candidatures.findVerrouilleeById(CANDIDATURE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.retirer(CANDIDATURE, sessionLina))
                .isInstanceOf(ObjetIntrouvableException.class);
    }

    @Test
    @DisplayName("CA-07.2 – T-07.4 : retirer la candidature d'un autre étudiant est interdit et ne change rien")
    void candidatureDAutrui() {
        Candidature deHugo = candidature(hugo);
        when(candidatures.findVerrouilleeById(CANDIDATURE)).thenReturn(Optional.of(deHugo));

        assertThatThrownBy(() -> service.retirer(CANDIDATURE, sessionLina)).isInstanceOf(AccessDeniedException.class);

        assertThat(deHugo.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(deHugo.getHistorique()).hasSize(1);
    }

    @Test
    @DisplayName("CA-07.1 – T-07.4 : la candidature est lue sous verrou, sans autre lecture, puis retirée (D-16)")
    void verrouilleLaCandidature() {
        Candidature deLina = candidature(lina);
        when(candidatures.findVerrouilleeById(CANDIDATURE)).thenReturn(Optional.of(deLina));

        service.retirer(CANDIDATURE, sessionLina);

        assertThat(deLina.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        verify(candidatures).findVerrouilleeById(CANDIDATURE);
        verifyNoMoreInteractions(candidatures, offres, utilisateurs);
    }

    private Candidature candidature(Utilisateur etudiant) {
        Offre offre = avecId(new Offre(new ContenuOffre("Offre", "Projet", 12, "Orléans", 1), informatique, novatek,
                StatutOffre.PUBLIEE), 10L);
        return avecId(Candidature.envoyer(etudiant, offre, "Lettre", List.of(), Instant.now()), CANDIDATURE);
    }

    private Utilisateur etudiant(Long id, String identifiant) {
        return avecId(new Utilisateur(identifiant, "Prénom", "Nom", "hache", Role.ETUDIANT, informatique, null), id);
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
