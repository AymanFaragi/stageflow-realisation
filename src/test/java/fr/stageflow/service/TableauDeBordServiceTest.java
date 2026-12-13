package fr.stageflow.service;

import fr.stageflow.Fabrique;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.repository.UtilisateurRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class TableauDeBordServiceTest {

    @Mock
    private OffreRepository offreRepository;
    @Mock
    private CandidatureRepository candidatureRepository;
    @Mock
    private UtilisateurRepository utilisateurRepository;
    @InjectMocks
    private TableauDeBordService service;

    @Test
    void calculeLesIndicateursDeLaFiliere() {
        Filiere info = Fabrique.filiere("INFO");
        Utilisateur responsable = Fabrique.responsable(info);
        lenient().when(offreRepository.countByFiliereAndStatut(eq(info), any())).thenReturn(0L);
        when(offreRepository.countByFiliereAndStatut(info, StatutOffre.PUBLIEE)).thenReturn(3L);
        when(offreRepository.countByFiliereAndStatut(info, StatutOffre.BROUILLON)).thenReturn(2L);
        lenient().when(candidatureRepository.countByOffreFiliereAndStatut(eq(info), any())).thenReturn(0L);
        when(candidatureRepository.countByOffreFiliereAndStatut(info, StatutCandidature.ACCEPTEE)).thenReturn(1L);
        when(candidatureRepository.countByOffreFiliere(info)).thenReturn(7L);
        when(utilisateurRepository.countByRoleAndFiliere(Role.ETUDIANT, info)).thenReturn(3L);
        when(candidatureRepository.compterEtudiantsPlaces(info)).thenReturn(1L);

        TableauDeBord tableau = service.calculer(responsable);

        assertThat(tableau.filiere()).isSameAs(info);
        assertThat(tableau.offresParStatut()).containsEntry(StatutOffre.PUBLIEE, 3L)
                .containsEntry(StatutOffre.BROUILLON, 2L).containsEntry(StatutOffre.POURVUE, 0L)
                .hasSize(StatutOffre.values().length);
        assertThat(tableau.totalOffres()).isEqualTo(5);
        assertThat(tableau.totalCandidatures()).isEqualTo(7);
        assertThat(tableau.candidaturesParStatut()).containsEntry(StatutCandidature.ACCEPTEE, 1L);
        assertThat(tableau.nombreEtudiants()).isEqualTo(3);
        assertThat(tableau.etudiantsPlaces()).isEqualTo(1);
        assertThat(tableau.tauxPlacement()).isCloseTo(33.33, within(0.01));
    }

    @Test
    void reserveAuResponsable() {
        Utilisateur etudiant = Fabrique.etudiant(Fabrique.filiere("X"));
        assertThatThrownBy(() -> service.calculer(etudiant)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void tauxSansEtudiantVautZero() {
        assertThat(TableauDeBordService.taux(0, 0)).isZero();
        assertThat(TableauDeBordService.taux(2, 4)).isEqualTo(50.0);
    }
}
