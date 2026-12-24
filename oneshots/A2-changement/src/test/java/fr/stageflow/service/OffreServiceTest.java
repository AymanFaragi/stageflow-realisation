package fr.stageflow.service;

import fr.stageflow.Fabrique;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.OffreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unitaire")
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OffreServiceTest {

    @Mock
    private OffreRepository offres;
    @Mock
    private FiliereRepository filieres;
    @Mock
    private HistoriqueService historique;

    private OffreService service;
    private Filiere info;
    private Utilisateur tuteur;
    private Utilisateur responsable;

    @BeforeEach
    void preparer() {
        service = new OffreService(offres, filieres, historique, new ControleAcces(),
                Clock.fixed(Fabrique.MAINTENANT, ZoneOffset.UTC));
        info = Fabrique.filiere("INFO");
        tuteur = Fabrique.tuteur(Fabrique.entreprise("ACME"));
        responsable = Fabrique.responsable(info);
        when(filieres.findById(info.getId())).thenReturn(Optional.of(info));
        when(offres.save(any(Offre.class))).thenAnswer(i -> Fabrique.avecId(i.getArgument(0)));
    }

    private DonneesOffre donnees() {
        return new DonneesOffre("  Développeur  ", "Description", info.getId(), 12, "Lyon", 2, Fabrique.DATE_LIMITE);
    }

    private Offre enregistrer(Offre offre) {
        when(offres.findById(offre.getId())).thenReturn(Optional.of(offre));
        return offre;
    }

    @Test
    void creerProduitUnBrouillonHistorise() {
        Offre offre = service.creer(tuteur, donnees());
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getTitre()).isEqualTo("Développeur");
        assertThat(offre.getEntreprise()).isEqualTo(tuteur.getEntreprise());
        assertThat(offre.getDateCreation()).isEqualTo(Fabrique.MAINTENANT);
        verify(historique).tracerOffre(eq(offre), isNull(), eq(tuteur), any());
    }

    @Test
    void seulUnTuteurCreeUneOffre() {
        Utilisateur etudiant = Fabrique.etudiant(info);
        DonneesOffre d = donnees();
        assertThatThrownBy(() -> service.creer(etudiant, d)).isInstanceOf(AccesRefuseException.class);
        verify(offres, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void titreObligatoire(String titre) {
        DonneesOffre d = new DonneesOffre(titre, "D", info.getId(), 4, "Lyon", 1, Fabrique.DATE_LIMITE);
        assertThatThrownBy(() -> service.creer(tuteur, d))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("titre");
    }

    @Test
    void controlesDeSaisie() {
        assertThatThrownBy(() -> service.creer(tuteur, new DonneesOffre("T", "D", null, 4, "Lyon", 1, Fabrique.DATE_LIMITE)))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("filière");
        assertThatThrownBy(() -> service.creer(tuteur, new DonneesOffre("T", "D", 999L, 4, "Lyon", 1, Fabrique.DATE_LIMITE)))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("inconnue");
        assertThatThrownBy(() -> service.creer(tuteur, new DonneesOffre("T", "D", info.getId(), 0, "Lyon", 1, Fabrique.DATE_LIMITE)))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("durée");
        assertThatThrownBy(() -> service.creer(tuteur, new DonneesOffre("T", "D", info.getId(), 4, "Lyon", 51, Fabrique.DATE_LIMITE)))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("postes");
        assertThatThrownBy(() -> service.creer(tuteur, new DonneesOffre("T", "D", info.getId(), null, "Lyon", 1, Fabrique.DATE_LIMITE)))
                .isInstanceOf(RegleMetierException.class);
        String tropLong = "x".repeat(151);
        assertThatThrownBy(() -> service.creer(tuteur, new DonneesOffre(tropLong, "D", info.getId(), 4, "L", 1, Fabrique.DATE_LIMITE)))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("150");
    }

    @Test
    void modifierUnBrouillonDeSonEntreprise() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        service.modifier(Fabrique.tuteur(tuteur.getEntreprise()), offre.getId(),
                new DonneesOffre("Nouveau", "D", info.getId(), 6, "Paris", 3, Fabrique.DATE_LIMITE));
        assertThat(offre.getTitre()).isEqualTo("Nouveau");
        assertThat(offre.getNombrePostes()).isEqualTo(3);
    }

    @Test
    void unTuteurDUneAutreEntrepriseNePeutPasModifier() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        Utilisateur autre = Fabrique.tuteur(Fabrique.entreprise("GLOBEX"));
        DonneesOffre d = donnees();
        Long id = offre.getId();
        assertThatThrownBy(() -> service.modifier(autre, id, d)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void modifierUneOffreSoumiseEstInterdit() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        offre.soumettre(Fabrique.AUJOURDHUI);
        DonneesOffre d = donnees();
        Long id = offre.getId();
        assertThatThrownBy(() -> service.modifier(tuteur, id, d)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void soumettrePuisPublier() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        service.soumettre(tuteur, offre.getId());
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        verify(historique).tracerOffre(offre, StatutOffre.BROUILLON, tuteur, null);
        service.publier(responsable, offre.getId());
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        verify(historique).tracerOffre(offre, StatutOffre.SOUMISE, responsable, null);
    }

    @Test
    void soumettreDeuxFoisEstRefuse() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        service.soumettre(tuteur, offre.getId());
        Long id = offre.getId();
        assertThatThrownBy(() -> service.soumettre(tuteur, id)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void publierUnBrouillonEstInterdit() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        Long id = offre.getId();
        assertThatThrownBy(() -> service.publier(responsable, id)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unResponsableDUneAutreFiliereNePeutPasPublier() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        offre.soumettre(Fabrique.AUJOURDHUI);
        Utilisateur autre = Fabrique.responsable(Fabrique.filiere("GEA"));
        Long id = offre.getId();
        assertThatThrownBy(() -> service.publier(autre, id)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void refuserAvecMotif() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        offre.soumettre(Fabrique.AUJOURDHUI);
        service.refuser(responsable, offre.getId(), "  À préciser ");
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getMotifRefus()).isEqualTo("À préciser");
        verify(historique).tracerOffre(offre, StatutOffre.SOUMISE, responsable, "À préciser");
    }

    @Test
    void refuserSansMotifEstInterdit() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        offre.soumettre(Fabrique.AUJOURDHUI);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.refuser(responsable, id, " ")).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> service.refuser(responsable, id, null)).isInstanceOf(RegleMetierException.class);
        String tropLong = "m".repeat(1001);
        assertThatThrownBy(() -> service.refuser(responsable, id, tropLong)).isInstanceOf(RegleMetierException.class);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }

    @Test
    void offreIntrouvable() {
        when(offres.findById(42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.consulterPourTuteur(tuteur, 42L))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    @Test
    void rechercheEtudiantLimiteeAuxOffresPublieesDeSaFiliere() {
        Utilisateur etudiant = Fabrique.etudiant(info);
        service.rechercherPourEtudiant(etudiant, "  JAVA ", null);
        verify(offres).rechercher(info, StatutOffre.PUBLIEE, "java", "", Fabrique.AUJOURDHUI);
    }

    @Test
    void consultationEtudiant() {
        Utilisateur etudiant = Fabrique.etudiant(info);
        Offre brouillon = enregistrer(Fabrique.offre(tuteur, info, 1));
        Long id = brouillon.getId();
        assertThatThrownBy(() -> service.consulterPourEtudiant(etudiant, id)).isInstanceOf(AccesRefuseException.class);
        Offre publiee = enregistrer(Fabrique.offrePubliee(tuteur, info, 1));
        assertThat(service.consulterPourEtudiant(etudiant, publiee.getId())).isSameAs(publiee);
        Offre expiree = enregistrer(Fabrique.offreExpiree(tuteur, info, 1));
        Long idExpiree = expiree.getId();
        assertThatThrownBy(() -> service.consulterPourEtudiant(etudiant, idExpiree))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void creerEtModifierEnregistrentLaDateLimite() {
        Offre offre = service.creer(tuteur, donnees());
        assertThat(offre.getDateLimite()).isEqualTo(Fabrique.DATE_LIMITE);
        when(offres.findById(offre.getId())).thenReturn(Optional.of(offre));
        service.modifier(tuteur, offre.getId(), new DonneesOffre("T", "D", info.getId(), 4, "Lyon", 1, null));
        assertThat(offre.getDateLimite()).isNull();
    }

    @Test
    void soumettreExigeUneDateLimiteNonPassee() {
        Offre sansDate = service.creer(tuteur, new DonneesOffre("T", "D", info.getId(), 4, "Lyon", 1, null));
        when(offres.findById(sansDate.getId())).thenReturn(Optional.of(sansDate));
        Long idSansDate = sansDate.getId();
        assertThatThrownBy(() -> service.soumettre(tuteur, idSansDate))
                .isInstanceOf(RegleMetierException.class)
                .hasMessage("La date limite de candidature est obligatoire pour soumettre l'offre.");

        Offre passee = service.creer(tuteur, new DonneesOffre("T", "D", info.getId(), 4, "Lyon", 1,
                Fabrique.AUJOURDHUI.minusDays(1)));
        when(offres.findById(passee.getId())).thenReturn(Optional.of(passee));
        Long idPassee = passee.getId();
        assertThatThrownBy(() -> service.soumettre(tuteur, idPassee))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("déjà passée");
        assertThat(passee.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        verify(historique, never()).tracerOffre(any(), eq(StatutOffre.BROUILLON), any(), any());

        Offre aujourdhui = service.creer(tuteur, new DonneesOffre("T", "D", info.getId(), 4, "Lyon", 1,
                Fabrique.AUJOURDHUI));
        when(offres.findById(aujourdhui.getId())).thenReturn(Optional.of(aujourdhui));
        service.soumettre(tuteur, aujourdhui.getId());
        assertThat(aujourdhui.getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }

    @Test
    void publierUneOffreDontLaDateLimiteEstPasseeEstRefuse() {
        Offre offre = Fabrique.offre(tuteur, info, 1);
        offre.modifier("T", "D", info, 4, "Lyon", 1, Fabrique.AUJOURDHUI.minusDays(10));
        ReflectionTestUtils.setField(offre, "statut", StatutOffre.SOUMISE);
        enregistrer(offre);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.publier(responsable, id))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("date limite");
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        // le responsable peut encore la refuser pour que le tuteur corrige la date
        service.refuser(responsable, id, "Date limite dépassée");
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    @Test
    void aujourdhuiSuitLHorloge() {
        assertThat(service.aujourdhui()).isEqualTo(Fabrique.AUJOURDHUI);
    }

    @Test
    void listes() {
        when(offres.findByEntrepriseOrderByDateCreationDesc(tuteur.getEntreprise())).thenReturn(List.of());
        assertThat(service.listerPourTuteur(tuteur)).isEmpty();
        when(offres.findByFiliereOrderByDateCreationDesc(info)).thenReturn(List.of());
        assertThat(service.listerPourResponsable(responsable)).isEmpty();
        Utilisateur etudiant = Fabrique.etudiant(info);
        assertThatThrownBy(() -> service.listerPourResponsable(etudiant)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void normalisationDesCriteres() {
        assertThat(OffreService.normaliser(null)).isEmpty();
        assertThat(OffreService.normaliser(" 100%_Lyon ")).isEqualTo("100lyon");
    }
}
