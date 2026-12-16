package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.stageflow.JeuDeDonnees;
import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.OffreRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class OffreServiceTest {

    private static final Long ID = 7L;

    private final OffreRepository offres = mock(OffreRepository.class);
    private final OffreService service = new OffreService(offres);
    private final Filiere informatique = filiere(1L, "Informatique");
    private final UtilisateurConnecte lina = new UtilisateurConnecte(
            new Utilisateur("lina.morel", "Lina", "Morel", "hache", Role.ETUDIANT, informatique, null));

    @Test
    @DisplayName("CA-01.3 – T-01.4 : une offre absente est introuvable")
    void offreAbsente() {
        when(offres.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consulter(ID, lina)).isInstanceOf(ObjetIntrouvableException.class);
    }

    @Test
    @DisplayName("CA-01.3 – T-01.4 : une offre publiée d'une autre filière est interdite")
    void offreAutreFiliere() {
        enBase(StatutOffre.PUBLIEE, filiere(2L, "Gestion"));

        assertThatThrownBy(() -> service.consulter(ID, lina)).isInstanceOf(AccessDeniedException.class);
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, mode = EnumSource.Mode.EXCLUDE, names = "PUBLIEE")
    @DisplayName("CA-01.3 – T-01.4 : une offre de sa filière non publiée est interdite")
    void offreNonPubliee(StatutOffre statut) {
        enBase(statut, informatique);

        assertThatThrownBy(() -> service.consulter(ID, lina)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("CA-01.3 – T-01.4 : une offre publiée de sa filière est lisible")
    void offrePubliee() {
        enBase(StatutOffre.PUBLIEE, informatique);

        OffreDetail detail = service.consulter(ID, lina);

        assertThat(detail).isEqualTo(
                new OffreDetail("Testeur logiciel", "Écrire des tests", "Novatek", "Orléans", 12, 2));
    }

    private void enBase(StatutOffre statut, Filiere filiere) {
        Offre offre = JeuDeDonnees.offre("Testeur logiciel", "Écrire des tests", "Orléans", statut, filiere,
                new Entreprise("Novatek"));
        when(offres.findById(ID)).thenReturn(Optional.of(offre));
    }

    private static Filiere filiere(Long id, String nom) {
        Filiere filiere = new Filiere(nom);
        ReflectionTestUtils.setField(filiere, "id", id);
        return filiere;
    }
}
