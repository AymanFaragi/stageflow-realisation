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
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@Tag("unitaire")
@ExtendWith(MockitoExtension.class)
class TableauDeBordServiceTest {

    @Mock
    private OffreRepository offres;
    @Mock
    private CandidatureRepository candidatures;
    @Mock
    private UtilisateurRepository utilisateurs;
    @Spy
    private ControleAcces acces = new ControleAcces();
    @InjectMocks
    private TableauDeBordService service;

    @Test
    void calculeLesIndicateursDeLaFiliere() {
        Filiere info = Fabrique.filiere("INFO");
        Utilisateur responsable = Fabrique.responsable(info);
        when(offres.countByFiliereAndStatut(eq(info), any())).thenReturn(0L);
        when(offres.countByFiliereAndStatut(info, StatutOffre.PUBLIEE)).thenReturn(3L);
        when(offres.countByFiliereAndStatut(info, StatutOffre.POURVUE)).thenReturn(1L);
        when(candidatures.countByOffreFiliereAndStatut(eq(info), any())).thenReturn(0L);
        when(candidatures.countByOffreFiliereAndStatut(info, StatutCandidature.SOUMISE)).thenReturn(7L);
        when(candidatures.countByOffreFiliere(info)).thenReturn(9L);
        when(utilisateurs.countByRoleAndFiliere(Role.ETUDIANT, info)).thenReturn(4L);
        when(candidatures.compterEtudiantsPlaces(info)).thenReturn(1L);

        TableauDeBord tableau = service.calculer(responsable);

        assertThat(tableau.offresParStatut()).containsEntry(StatutOffre.PUBLIEE, 3L)
                .containsEntry(StatutOffre.BROUILLON, 0L).hasSize(4);
        assertThat(tableau.totalOffres()).isEqualTo(4);
        assertThat(tableau.totalCandidatures()).isEqualTo(9);
        assertThat(tableau.candidaturesParStatut()).containsEntry(StatutCandidature.SOUMISE, 7L);
        assertThat(tableau.tauxPlacement()).isCloseTo(25.0, within(0.001));
    }

    @Test
    void tauxNulSansEtudiant() {
        TableauDeBord vide = new TableauDeBord(Map.of(), 0, Map.of(), 0, 0, 0);
        assertThat(vide.tauxPlacement()).isZero();
    }

    @Test
    void reserveAuxResponsables() {
        Utilisateur etudiant = Fabrique.etudiant(Fabrique.filiere("INFO"));
        assertThatThrownBy(() -> service.calculer(etudiant)).isInstanceOf(AccesRefuseException.class);
    }
}
