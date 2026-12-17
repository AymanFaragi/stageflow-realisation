package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.RechercheOffre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.OffreRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class DateLimiteServiceTest {

    /** Le 10 mars 2027 à 12 h, heure de Paris. */
    private static final Clock LE_10_MARS = Clock.fixed(Instant.parse("2027-03-10T11:00:00Z"), ZoneOffset.UTC);
    private static final Long PASSEE = 7L;
    private static final Long ID_HUGO = 3L;

    private final OffreRepository offres = mock(OffreRepository.class);
    private final OffreService service = new OffreService(offres, LE_10_MARS);
    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final UtilisateurConnecte hugo = new UtilisateurConnecte(avecId(
            new Utilisateur("hugo.bernard", "Hugo", "Bernard", "hache", Role.ETUDIANT, informatique, null), ID_HUGO));

    @Test
    @DisplayName("CA-09.2 – T-09.7 : la recherche omet l'offre datée du 9 mars, garde celle du 10 mars")
    void rechercheSansLesOffresFermees() {
        when(offres.findByFiliereIdAndStatut(1L, StatutOffre.PUBLIEE))
                .thenReturn(List.of(offre("Développeur Java", "2027-03-09"), offre("Testeur Java", "2027-03-10")));

        List<OffreResume> trouvees = service.rechercher(new RechercheOffre("java", null), hugo);

        assertThat(trouvees).extracting(OffreResume::titre).containsExactly("Testeur Java");
    }

    @Test
    @DisplayName("CA-09.2 – T-09.7 : une offre datée du 9 mars est interdite sans candidature, lisible avec")
    void consultationSelonLaCandidature() {
        when(offres.findById(PASSEE)).thenReturn(Optional.of(offre("Développeur Java", "2027-03-09")));

        assertThatThrownBy(() -> service.consulter(PASSEE, hugo)).isInstanceOf(AccessDeniedException.class);
        when(offres.aRecuLaCandidatureDe(PASSEE, ID_HUGO)).thenReturn(true);
        assertThat(service.consulter(PASSEE, hugo).titre()).isEqualTo("Développeur Java");
    }

    private Offre offre(String titre, String dateLimite) {
        return new Offre(new ContenuOffre(titre, "Participer à un projet", 12, "Orléans", 1),
                LocalDate.parse(dateLimite), informatique, new Entreprise("Novatek"), StatutOffre.PUBLIEE);
    }

    private static <T> T avecId(T objet, Long id) {
        ReflectionTestUtils.setField(objet, "id", id);
        return objet;
    }
}
