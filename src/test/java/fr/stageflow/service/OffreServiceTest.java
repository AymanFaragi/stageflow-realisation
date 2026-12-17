package fr.stageflow.service;

import fr.stageflow.Fabrique;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TransitionInterditeException;
import fr.stageflow.domain.TypeObjet;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.OffreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OffreServiceTest {

    @Mock
    private OffreRepository offreRepository;
    @Mock
    private FiliereRepository filiereRepository;
    @Mock
    private CandidatureRepository candidatureRepository;
    @Mock
    private HistoriqueService historiqueService;

    private static final LocalDate AUJOURDHUI = Fabrique.MAINTENANT.toLocalDate();

    private OffreService service;

    private final Filiere info = Fabrique.filiere("INFO");
    private final Filiere gea = Fabrique.filiere("GEA");
    private final Entreprise acme = Fabrique.entreprise("ACME");
    private final Entreprise autre = Fabrique.entreprise("Autre");
    private final Utilisateur tuteur = Fabrique.tuteur(acme);
    private final Utilisateur tuteurAutre = Fabrique.tuteur(autre);
    private final Utilisateur respInfo = Fabrique.responsable(info);
    private final Utilisateur respGea = Fabrique.responsable(gea);
    private final Utilisateur etudiantInfo = Fabrique.etudiant(info);

    @BeforeEach
    void preparer() {
        Clock horloge = Clock.fixed(Fabrique.MAINTENANT.atZone(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        service = new OffreService(offreRepository, filiereRepository, candidatureRepository,
                historiqueService, horloge);
        when(filiereRepository.findById(info.getId())).thenReturn(Optional.of(info));
        when(offreRepository.save(any(Offre.class))).thenAnswer(i -> Fabrique.avecId(i.getArgument(0)));
    }

    private OffreDonnees donnees() {
        return new OffreDonnees("  Développeur  ", "Description", info.getId(), 12, "Lyon", 2,
                Fabrique.DATE_LIMITE);
    }

    private Offre enregistrer(Offre offre) {
        when(offreRepository.findById(offre.getId())).thenReturn(Optional.of(offre));
        return offre;
    }

    @Test
    void unTuteurCreeUneOffreEnBrouillonHistorisee() {
        Offre offre = service.creer(tuteur, donnees());

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getTitre()).isEqualTo("Développeur");
        assertThat(offre.getEntreprise()).isSameAs(acme);
        assertThat(offre.getDateCreation()).isEqualTo(Fabrique.MAINTENANT);
        verify(historiqueService).enregistrer(TypeObjet.OFFRE, offre.getId(), null, StatutOffre.BROUILLON,
                tuteur, "Création de l'offre");
    }

    @Test
    void seulUnTuteurPeutCreerUneOffre() {
        assertThatThrownBy(() -> service.creer(etudiantInfo, donnees())).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.creer(respInfo, donnees())).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void creationAvecDonneesInvalidesRefusee() {
        OffreDonnees invalide = new OffreDonnees("", "d", info.getId(), 12, "Lyon", 1, null);
        assertThatThrownBy(() -> service.creer(tuteur, invalide)).isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("titre");
        verify(offreRepository, never()).save(any());
    }

    @Test
    void creationAvecFiliereInconnueRefusee() {
        OffreDonnees donnees = new OffreDonnees("t", "d", 999_999L, 12, "Lyon", 1, null);
        assertThatThrownBy(() -> service.creer(tuteur, donnees)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void modificationParUnTuteurDUneAutreEntrepriseRefusee() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        OffreDonnees donnees = donnees();
        Long id = offre.getId();
        assertThatThrownBy(() -> service.modifier(id, tuteurAutre, donnees))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void modificationDUneOffreSoumiseRefusee() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        offre.passerA(StatutOffre.SOUMISE);
        OffreDonnees donnees = donnees();
        Long id = offre.getId();
        assertThatThrownBy(() -> service.modifier(id, tuteur, donnees))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void modificationDUnBrouillon() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        LocalDate nouvelleLimite = Fabrique.DATE_LIMITE.plusDays(10);
        service.modifier(offre.getId(), tuteur,
                new OffreDonnees("Nouveau", "Desc", info.getId(), 4, "Nice", 3, nouvelleLimite));
        assertThat(offre.getTitre()).isEqualTo("Nouveau");
        assertThat(offre.getNombrePostes()).isEqualTo(3);
        assertThat(offre.getLieu()).isEqualTo("Nice");
        assertThat(offre.getDateLimite()).isEqualTo(nouvelleLimite);
    }

    @Test
    void creationDUnBrouillonSansDateLimitePermise() {
        Offre offre = service.creer(tuteur, new OffreDonnees("t", "d", info.getId(), 4, "Lyon", 1, null));
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getDateLimite()).isNull();
    }

    // ----- Date limite de candidature -----

    @Test
    void soumissionSansDateLimiteRefusee() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1, null));
        Long id = offre.getId();
        assertThatThrownBy(() -> service.soumettre(id, tuteur)).isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("date limite").hasMessageContaining("obligatoire");
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        verify(historiqueService, never()).enregistrer(any(), any(), any(), eq(StatutOffre.SOUMISE), any(), any());
    }

    @Test
    void soumissionAvecDateLimitePasseeRefusee() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1, AUJOURDHUI.minusDays(1)));
        Long id = offre.getId();
        assertThatThrownBy(() -> service.soumettre(id, tuteur)).isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("déjà passée");
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);

        // après report de la date limite, la soumission est acceptée
        service.modifier(id, tuteur, donnees());
        service.soumettre(id, tuteur);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }

    @Test
    void soumissionLeJourDeLaDateLimiteAcceptee() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1, AUJOURDHUI));
        service.soumettre(offre.getId(), tuteur);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }

    @Test
    void publicationApresLaDateLimiteRefusee() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1, AUJOURDHUI.minusDays(1)));
        offre.passerA(StatutOffre.SOUMISE);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.publier(id, respInfo)).isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("date limite");
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        // le responsable peut toujours la refuser pour que le tuteur la reporte
        service.refuser(id, respInfo, "Date limite à reporter");
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
    }

    @Test
    void uneOffreDontLaDateLimiteEstPasseeResteVisibleDuTuteurEtDuResponsable() {
        Offre close = enregistrer(Fabrique.offrePubliee(tuteur, info, 1, AUJOURDHUI.minusDays(1)));
        Long id = close.getId();
        assertThat(service.consulterPourTuteur(id, tuteur)).isSameAs(close);
        assertThat(service.consulterPourResponsable(id, respInfo)).isSameAs(close);
    }

    @Test
    void unEtudiantNeVoitPlusUneOffreDontLaDateLimiteEstPassee() {
        Offre close = enregistrer(Fabrique.offrePubliee(tuteur, info, 1, AUJOURDHUI.minusDays(1)));
        Offre dernierJour = enregistrer(Fabrique.offrePubliee(tuteur, info, 1, AUJOURDHUI));
        Long id = close.getId();
        assertThat(service.consulterPourEtudiant(dernierJour.getId(), etudiantInfo)).isSameAs(dernierJour);
        assertThatThrownBy(() -> service.consulterPourEtudiant(id, etudiantInfo))
                .isInstanceOf(AccesRefuseException.class);

        // ... sauf s'il y a déjà candidaté
        when(candidatureRepository.existsByOffreAndEtudiant(close, etudiantInfo)).thenReturn(true);
        assertThat(service.consulterPourEtudiant(id, etudiantInfo)).isSameAs(close);
    }

    @Test
    void soumissionPuisPublicationParLeResponsableDeLaFiliere() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        service.soumettre(offre.getId(), tuteur);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
        verify(historiqueService).enregistrer(TypeObjet.OFFRE, offre.getId(), StatutOffre.BROUILLON,
                StatutOffre.SOUMISE, tuteur, null);

        service.publier(offre.getId(), respInfo);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        verify(historiqueService).enregistrer(TypeObjet.OFFRE, offre.getId(), StatutOffre.SOUMISE,
                StatutOffre.PUBLIEE, respInfo, null);
    }

    @Test
    void soumettreDeuxFoisEstInterdit() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        service.soumettre(offre.getId(), tuteur);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.soumettre(id, tuteur)).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void publicationParUnResponsableDUneAutreFiliereRefusee() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        offre.passerA(StatutOffre.SOUMISE);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.publier(id, respGea)).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.publier(id, tuteur)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void publicationDUnBrouillonRefusee() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        Long id = offre.getId();
        assertThatThrownBy(() -> service.publier(id, respInfo)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void refusAvecMotifRameneEnBrouillon() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        offre.passerA(StatutOffre.SOUMISE);

        service.refuser(offre.getId(), respInfo, "  Trop vague  ");

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getDernierMotifRefus()).isEqualTo("Trop vague");
        verify(historiqueService).enregistrer(TypeObjet.OFFRE, offre.getId(), StatutOffre.SOUMISE,
                StatutOffre.BROUILLON, respInfo, "Refus : Trop vague");

        // l'offre redevient modifiable puis re-soumissible, et la publication efface le motif
        service.modifier(offre.getId(), tuteur, donnees());
        service.soumettre(offre.getId(), tuteur);
        service.publier(offre.getId(), respInfo);
        assertThat(offre.getDernierMotifRefus()).isNull();
    }

    @Test
    void refusSansMotifOuMotifTropLongInterdit() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        offre.passerA(StatutOffre.SOUMISE);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.refuser(id, respInfo, "   ")).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> service.refuser(id, respInfo, null)).isInstanceOf(RegleMetierException.class);
        String tropLong = "x".repeat(OffreService.MOTIF_MAX + 1);
        assertThatThrownBy(() -> service.refuser(id, respInfo, tropLong)).isInstanceOf(RegleMetierException.class);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.SOUMISE);
    }

    @Test
    void refusDUneOffrePublieeInterdit() {
        Offre offre = enregistrer(Fabrique.offrePubliee(tuteur, info, 1));
        Long id = offre.getId();
        assertThatThrownBy(() -> service.refuser(id, respInfo, "motif")).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void offreIntrouvable() {
        when(offreRepository.findById(42L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.consulterPourTuteur(42L, tuteur))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    @Test
    void consultationsRestreintes() {
        Offre offre = enregistrer(Fabrique.offre(tuteur, info, 1));
        Long id = offre.getId();
        assertThat(service.consulterPourTuteur(id, tuteur)).isSameAs(offre);
        assertThatThrownBy(() -> service.consulterPourTuteur(id, tuteurAutre)).isInstanceOf(AccesRefuseException.class);
        assertThat(service.consulterPourResponsable(id, respInfo)).isSameAs(offre);
        assertThatThrownBy(() -> service.consulterPourResponsable(id, respGea)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void unEtudiantNeVoitQueLesOffresPublieesDeSaFiliere() {
        Offre brouillon = enregistrer(Fabrique.offre(tuteur, info, 1));
        Offre publiee = enregistrer(Fabrique.offrePubliee(tuteur, info, 1));
        Offre autreFiliere = enregistrer(Fabrique.offrePubliee(tuteur, gea, 1));
        Long idBrouillon = brouillon.getId();
        Long idAutre = autreFiliere.getId();

        assertThat(service.consulterPourEtudiant(publiee.getId(), etudiantInfo)).isSameAs(publiee);
        assertThatThrownBy(() -> service.consulterPourEtudiant(idBrouillon, etudiantInfo))
                .isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.consulterPourEtudiant(idAutre, etudiantInfo))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void unEtudiantVoitUneOffrePourvueAuquelIlACandidate() {
        Offre pourvue = enregistrer(Fabrique.offrePubliee(tuteur, info, 1));
        pourvue.passerA(StatutOffre.POURVUE);
        when(candidatureRepository.existsByOffreAndEtudiant(pourvue, etudiantInfo)).thenReturn(true);
        assertThat(service.consulterPourEtudiant(pourvue.getId(), etudiantInfo)).isSameAs(pourvue);
    }

    @Test
    void rechercheEtudiantUtiliseSaFiliereEtDesMotifsEchappes() {
        when(offreRepository.rechercher(info, StatutOffre.PUBLIEE, "%java%", "%", AUJOURDHUI)).thenReturn(List.of());
        assertThat(service.rechercherPourEtudiant(etudiantInfo, " Java ", null)).isEmpty();
        // la date du jour est transmise pour exclure les offres dont la date limite est passée
        verify(offreRepository).rechercher(eq(info), eq(StatutOffre.PUBLIEE), eq("%java%"), eq("%"),
                eq(AUJOURDHUI));
        assertThatThrownBy(() -> service.rechercherPourEtudiant(tuteur, "x", "y"))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void motifLikeEchappeLesCaracteresSpeciaux() {
        assertThat(OffreService.motifLike(null)).isEqualTo("%");
        assertThat(OffreService.motifLike("  ")).isEqualTo("%");
        assertThat(OffreService.motifLike("100%_A\\b")).isEqualTo("%100\\%\\_a\\\\b%");
    }

    @Test
    void listesParRole() {
        when(offreRepository.findByEntrepriseOrderByDateCreationDescIdDesc(acme)).thenReturn(List.of());
        when(offreRepository.findByFiliereOrderByDateCreationDescIdDesc(info)).thenReturn(List.of());
        when(offreRepository.findByFiliereAndStatutOrderByDateCreationDescIdDesc(info, StatutOffre.SOUMISE))
                .thenReturn(List.of());
        assertThat(service.listerPourTuteur(tuteur)).isEmpty();
        assertThat(service.listerPourResponsable(respInfo, null)).isEmpty();
        assertThat(service.listerPourResponsable(respInfo, StatutOffre.SOUMISE)).isEmpty();
        verify(offreRepository).findByFiliereAndStatutOrderByDateCreationDescIdDesc(info, StatutOffre.SOUMISE);
        assertThatThrownBy(() -> service.listerPourTuteur(respInfo)).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.listerPourResponsable(tuteur, null)).isInstanceOf(AccesRefuseException.class);
    }
}
