package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.CandidatureRepository;
import fr.stageflow.persistance.FiliereRepository;
import fr.stageflow.persistance.NombreParStatut;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class TableauDeBordServiceTest {

    private static final Long INFORMATIQUE = 1L;
    private static final Long GESTION = 2L;

    private final FiliereRepository filieres = mock(FiliereRepository.class);
    private final OffreRepository offres = mock(OffreRepository.class);
    private final CandidatureRepository candidatures = mock(CandidatureRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final TableauDeBordService service =
            new TableauDeBordService(filieres, offres, candidatures, utilisateurs);

    private final Filiere informatique = avecId(new Filiere("Informatique"), INFORMATIQUE);
    private final UtilisateurConnecte claire = new UtilisateurConnecte(avecId(new Utilisateur("claire.fontaine",
            "Claire", "Fontaine", "hache", Role.RESPONSABLE, informatique, null), 30L));

    @Test
    @DisplayName("CA-08.2 – T-08.3 : un statut absent du comptage vaut 0")
    void completeParDesZeros() {
        when(filieres.findById(INFORMATIQUE)).thenReturn(Optional.of(informatique));
        when(offres.compterParStatut(INFORMATIQUE)).thenReturn(List.of(nombre(StatutOffre.PUBLIEE, 3)));
        when(candidatures.countByOffreFiliereId(INFORMATIQUE)).thenReturn(4L);
        when(utilisateurs.countByRoleAndFiliereId(Role.ETUDIANT, INFORMATIQUE)).thenReturn(3L);
        when(candidatures.compterEtudiantsPlaces(INFORMATIQUE)).thenReturn(1L);

        TableauDeBord tableau = service.consulter(INFORMATIQUE, claire);

        assertThat(tableau).isEqualTo(new TableauDeBord("Informatique", 0, 0, 3, 0, 4, 1, 3, new BigDecimal("33.3")));
    }

    @Test
    @DisplayName("CA-08.2 – T-08.3 : sans étudiant, le tableau de bord n'a pas de taux")
    void sansTaux() {
        when(filieres.findById(INFORMATIQUE)).thenReturn(Optional.of(informatique));

        assertThat(service.consulter(INFORMATIQUE, claire).tauxDePlacement()).isNull();
    }

    @Test
    @DisplayName("CA-08.3 – T-08.3 : une filière inexistante donne « introuvable »")
    void filiereAbsente() {
        when(filieres.findById(GESTION)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consulter(GESTION, claire)).isInstanceOf(ObjetIntrouvableException.class);
    }

    @Test
    @DisplayName("CA-08.3 – T-08.3 : la filière d'un autre responsable est interdite, sans aucun comptage")
    void autreFiliere() {
        when(filieres.findById(GESTION)).thenReturn(Optional.of(avecId(new Filiere("Gestion"), GESTION)));

        assertThatThrownBy(() -> service.consulter(GESTION, claire)).isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(offres, candidatures, utilisateurs);
    }

    private static NombreParStatut nombre(StatutOffre statut, long nombre) {
        return new NombreParStatut() {
            @Override
            public StatutOffre getStatut() {
                return statut;
            }

            @Override
            public long getNombre() {
                return nombre;
            }
        };
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
