package fr.stageflow.service;

import fr.stageflow.Fabrique;
import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TypeObjet;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.OffreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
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
class CandidatureServiceTest {

    @Mock
    private CandidatureRepository candidatureRepository;
    @Mock
    private OffreRepository offreRepository;
    @Mock
    private FiliereRepository filiereRepository;
    @Mock
    private HistoriqueService historiqueService;

    private CandidatureService service;

    private final Filiere info = Fabrique.filiere("INFO");
    private final Filiere gea = Fabrique.filiere("GEA");
    private final Entreprise acme = Fabrique.entreprise("ACME");
    private final Utilisateur tuteur = Fabrique.tuteur(acme);
    private final Utilisateur tuteurAutre = Fabrique.tuteur(Fabrique.entreprise("Autre"));
    private final Utilisateur etudiant = Fabrique.etudiant(info);
    private final Utilisateur autreEtudiant = Fabrique.etudiant(info);
    private final List<Candidature> base = new ArrayList<>();

    /** Service dont l'horloge est réglée sur l'instant donné. */
    private CandidatureService serviceA(LocalDateTime instant) {
        Clock horloge = Clock.fixed(instant.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        OffreService offreService = new OffreService(offreRepository, filiereRepository, candidatureRepository,
                historiqueService, horloge);
        return new CandidatureService(candidatureRepository, offreService, historiqueService, horloge);
    }

    @BeforeEach
    void preparer() {
        service = serviceA(Fabrique.MAINTENANT);

        // Dépôt simulé en mémoire pour les requêtes utilisées par le service
        when(candidatureRepository.save(any(Candidature.class))).thenAnswer(i -> {
            Candidature c = Fabrique.avecId(i.<Candidature>getArgument(0));
            base.add(c);
            return c;
        });
        when(candidatureRepository.findById(any())).thenAnswer(i -> base.stream()
                .filter(c -> c.getId().equals(i.getArgument(0))).findFirst());
        when(candidatureRepository.findByEtudiantAndStatutIn(any(), any())).thenAnswer(i -> base.stream()
                .filter(c -> c.getEtudiant() == i.getArgument(0) && c.estActive()).toList());
        when(candidatureRepository.findByOffreAndStatutIn(any(), any())).thenAnswer(i -> base.stream()
                .filter(c -> c.getOffre() == i.getArgument(0) && c.estActive()).toList());
        when(candidatureRepository.countByEtudiantAndStatutIn(any(), any())).thenAnswer(i -> base.stream()
                .filter(c -> c.getEtudiant() == i.getArgument(0) && c.estActive()).count());
        when(candidatureRepository.existsByEtudiantAndStatut(any(), any())).thenAnswer(i -> base.stream()
                .anyMatch(c -> c.getEtudiant() == i.getArgument(0) && c.getStatut() == i.getArgument(1)));
        when(candidatureRepository.existsByOffreAndEtudiant(any(), any())).thenAnswer(i -> base.stream()
                .anyMatch(c -> c.getOffre() == i.getArgument(0) && c.getEtudiant() == i.getArgument(1)));
    }

    private Offre publiee(Filiere filiere, int postes) {
        Offre offre = Fabrique.offrePubliee(tuteur, filiere, postes);
        when(offreRepository.findById(offre.getId())).thenReturn(Optional.of(offre));
        return offre;
    }

    private Offre publiee(Filiere filiere, int postes, LocalDate dateLimite) {
        Offre offre = Fabrique.offrePubliee(tuteur, filiere, postes, dateLimite);
        when(offreRepository.findById(offre.getId())).thenReturn(Optional.of(offre));
        return offre;
    }

    private Candidature retenue(Offre offre, Utilisateur qui) {
        Candidature c = service.candidater(offre.getId(), qui, "Lettre");
        service.changerStatutParTuteur(c.getId(), tuteur, StatutCandidature.EN_ETUDE);
        service.changerStatutParTuteur(c.getId(), tuteur, StatutCandidature.RETENUE);
        return c;
    }

    // ----- EF-06 / RG-03 -----

    @Test
    void candidatureAUneOffrePublieeDeSaFiliere() {
        Offre offre = publiee(info, 1);
        Candidature c = service.candidater(offre.getId(), etudiant, "  Ma motivation  ");
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(c.getLettreMotivation()).isEqualTo("Ma motivation");
        assertThat(c.getDateCandidature()).isEqualTo(Fabrique.MAINTENANT);
        verify(historiqueService).enregistrer(TypeObjet.CANDIDATURE, c.getId(), null, StatutCandidature.SOUMISE,
                etudiant, "Dépôt de la candidature");
    }

    @Test
    void candidatureAUneOffreDUneAutreFiliereRefusee() {
        Long id = publiee(gea, 1).getId();
        assertThatThrownBy(() -> service.candidater(id, etudiant, "Lettre")).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void candidatureAUneOffreNonPublieeRefusee() {
        Offre brouillon = Fabrique.offre(tuteur, info, 1);
        when(offreRepository.findById(brouillon.getId())).thenReturn(Optional.of(brouillon));
        Long id = brouillon.getId();
        assertThatThrownBy(() -> service.candidater(id, etudiant, "Lettre"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("publiée");
    }

    // ----- Date limite de candidature -----

    @Test
    void candidaturePossibleJusquALaDateLimiteIncluse() {
        Offre offre = publiee(info, 1, Fabrique.MAINTENANT.toLocalDate());
        Candidature c = service.candidater(offre.getId(), etudiant, "Lettre");
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
    }

    @Test
    void candidatureRefuseeApresLaDateLimite() {
        Offre offre = publiee(info, 1, Fabrique.MAINTENANT.toLocalDate().minusDays(1));
        Long id = offre.getId();
        assertThatThrownBy(() -> service.candidater(id, etudiant, "Lettre"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("date limite");
        assertThat(base).isEmpty();
    }

    @Test
    void lesCandidaturesDejaDeposeesSontTraiteesApresLaDateLimite() {
        Offre offre = publiee(info, 1, Fabrique.DATE_LIMITE);
        Candidature aRetenir = service.candidater(offre.getId(), etudiant, "Lettre");
        Candidature aRetirer = service.candidater(offre.getId(), autreEtudiant, "Lettre");

        CandidatureService apres = serviceA(Fabrique.DATE_LIMITE.plusDays(3).atTime(9, 0));
        Utilisateur retardataire = Fabrique.etudiant(info);
        Long id = offre.getId();
        assertThatThrownBy(() -> apres.candidater(id, retardataire, "Lettre"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("date limite");

        // EF-07, EF-09 et EF-08 restent possibles sur les candidatures déjà déposées
        apres.changerStatutParTuteur(aRetenir.getId(), tuteur, StatutCandidature.EN_ETUDE);
        apres.changerStatutParTuteur(aRetenir.getId(), tuteur, StatutCandidature.RETENUE);
        apres.retirer(aRetirer.getId(), autreEtudiant);
        apres.accepter(aRetenir.getId(), etudiant);
        assertThat(aRetenir.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(aRetirer.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
    }

    @Test
    void seulUnEtudiantPeutCandidater() {
        Long id = publiee(info, 1).getId();
        assertThatThrownBy(() -> service.candidater(id, tuteur, "Lettre")).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void lettreObligatoireEtLimitee() {
        Long id = publiee(info, 1).getId();
        assertThatThrownBy(() -> service.candidater(id, etudiant, "  ")).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> service.candidater(id, etudiant, null)).isInstanceOf(RegleMetierException.class);
        String tropLongue = "x".repeat(CandidatureService.LETTRE_MAX + 1);
        assertThatThrownBy(() -> service.candidater(id, etudiant, tropLongue)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void uneSeuleCandidatureParOffreMemeApresRetrait() {
        Offre offre = publiee(info, 1);
        Candidature c = service.candidater(offre.getId(), etudiant, "Lettre");
        service.retirer(c.getId(), etudiant);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.candidater(id, etudiant, "Encore"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("déjà candidaté");
    }

    @Test
    void auPlusCinqCandidaturesActives() {
        for (int i = 0; i < CandidatureService.MAX_CANDIDATURES_ACTIVES; i++) {
            service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        }
        Long sixieme = publiee(info, 1).getId();
        assertThatThrownBy(() -> service.candidater(sixieme, etudiant, "Lettre"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("5 candidatures actives");

        // après un retrait, une nouvelle candidature redevient possible
        service.retirer(base.get(0).getId(), etudiant);
        assertThat(service.candidater(sixieme, etudiant, "Lettre").getStatut()).isEqualTo(StatutCandidature.SOUMISE);
    }

    @Test
    void plusDeCandidatureApresAvoirAccepteUnStage() {
        Candidature c = retenue(publiee(info, 1), etudiant);
        service.accepter(c.getId(), etudiant);
        Long id = publiee(info, 1).getId();
        assertThatThrownBy(() -> service.candidater(id, etudiant, "Lettre"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("déjà accepté");
    }

    // ----- EF-07 -----

    @Test
    void parcoursDuTuteur() {
        Offre offre = publiee(info, 1);
        Candidature c = service.candidater(offre.getId(), etudiant, "Lettre");
        service.changerStatutParTuteur(c.getId(), tuteur, StatutCandidature.EN_ETUDE);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.EN_ETUDE);
        service.changerStatutParTuteur(c.getId(), tuteur, StatutCandidature.REFUSEE);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.REFUSEE);
        verify(historiqueService).enregistrer(TypeObjet.CANDIDATURE, c.getId(), StatutCandidature.EN_ETUDE,
                StatutCandidature.REFUSEE, tuteur, null);
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"RETENUE", "REFUSEE", "ACCEPTEE", "RETIREE", "SOUMISE"})
    void depuisSoumiseLeTuteurNePeutQuePasserEnEtude(StatutCandidature cible) {
        Candidature c = service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        Long id = c.getId();
        assertThatThrownBy(() -> service.changerStatutParTuteur(id, tuteur, cible))
                .isInstanceOf(RegleMetierException.class);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
    }

    @Test
    void leTuteurNePeutPasAccepterOuRetirerDepuisEnEtude() {
        Candidature c = service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        service.changerStatutParTuteur(c.getId(), tuteur, StatutCandidature.EN_ETUDE);
        Long id = c.getId();
        assertThatThrownBy(() -> service.changerStatutParTuteur(id, tuteur, StatutCandidature.ACCEPTEE))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> service.changerStatutParTuteur(id, tuteur, null))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unTuteurDUneAutreEntrepriseNePeutPasTraiterLaCandidature() {
        Candidature c = service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        Long id = c.getId();
        assertThatThrownBy(() -> service.changerStatutParTuteur(id, tuteurAutre, StatutCandidature.EN_ETUDE))
                .isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.consulterPourTuteur(id, tuteurAutre)).isInstanceOf(AccesRefuseException.class);
        assertThat(service.consulterPourTuteur(id, tuteur)).isSameAs(c);
    }

    // ----- EF-09 -----

    @Test
    void retraitPossibleTantQueNonRetenue() {
        Candidature soumise = service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        service.retirer(soumise.getId(), etudiant);
        assertThat(soumise.getStatut()).isEqualTo(StatutCandidature.RETIREE);

        Candidature enEtude = service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        service.changerStatutParTuteur(enEtude.getId(), tuteur, StatutCandidature.EN_ETUDE);
        service.retirer(enEtude.getId(), etudiant);
        assertThat(enEtude.getStatut()).isEqualTo(StatutCandidature.RETIREE);

        Long idRetenue = retenue(publiee(info, 1), etudiant).getId();
        assertThatThrownBy(() -> service.retirer(idRetenue, etudiant)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unEtudiantNePeutPasAgirSurLaCandidatureDUnAutre() {
        Candidature c = service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        Long id = c.getId();
        assertThatThrownBy(() -> service.retirer(id, autreEtudiant)).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.accepter(id, autreEtudiant)).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.consulterPourEtudiant(id, autreEtudiant))
                .isInstanceOf(AccesRefuseException.class);
        assertThat(service.consulterPourEtudiant(id, etudiant)).isSameAs(c);
    }

    @Test
    void candidatureIntrouvable() {
        assertThatThrownBy(() -> service.retirer(123_456L, etudiant))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    // ----- EF-08 -----

    @Test
    void accepterRetireLesAutresEtAttribueUnPoste() {
        Offre offre = publiee(info, 2);
        Candidature choisie = retenue(offre, etudiant);
        Candidature autreSoumise = service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        Candidature autreRetenue = retenue(publiee(info, 1), etudiant);

        service.accepter(choisie.getId(), etudiant);

        assertThat(choisie.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(autreSoumise.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        assertThat(autreRetenue.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        assertThat(offre.getPostesAttribues()).isEqualTo(1);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        verify(historiqueService).enregistrer(eq(TypeObjet.CANDIDATURE), eq(autreSoumise.getId()),
                eq(StatutCandidature.SOUMISE), eq(StatutCandidature.RETIREE), eq(etudiant), any());
    }

    @Test
    void offrePourvueQuandTousLesPostesSontAttribues() {
        Offre offre = publiee(info, 1);
        Candidature choisie = retenue(offre, etudiant);
        Candidature concurrente = service.candidater(offre.getId(), autreEtudiant, "Lettre");

        service.accepter(choisie.getId(), etudiant);

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(concurrente.getStatut()).isEqualTo(StatutCandidature.REFUSEE);
        verify(historiqueService).enregistrer(eq(TypeObjet.OFFRE), eq(offre.getId()), eq(StatutOffre.PUBLIEE),
                eq(StatutOffre.POURVUE), eq(etudiant), any());
        Long id = concurrente.getId();
        assertThatThrownBy(() -> service.changerStatutParTuteur(id, tuteur, StatutCandidature.EN_ETUDE))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void seuleUneCandidatureRetenuePeutEtreAcceptee() {
        Candidature c = service.candidater(publiee(info, 1).getId(), etudiant, "Lettre");
        Long id = c.getId();
        assertThatThrownBy(() -> service.accepter(id, etudiant)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void acceptationImpossibleSiPlusDePosteLibre() {
        Offre offre = publiee(info, 1);
        Candidature premiere = retenue(offre, etudiant);
        Candidature seconde = retenue(offre, autreEtudiant);
        service.accepter(premiere.getId(), etudiant);
        // la seconde a été refusée automatiquement : elle ne peut plus être acceptée
        assertThat(seconde.getStatut()).isEqualTo(StatutCandidature.REFUSEE);
        Long id = seconde.getId();
        assertThatThrownBy(() -> service.accepter(id, autreEtudiant)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void listesEtudiant() {
        Offre offre = publiee(info, 1);
        Candidature c = service.candidater(offre.getId(), etudiant, "Lettre");
        when(candidatureRepository.findByEtudiantOrderByDateCandidatureDescIdDesc(etudiant)).thenReturn(List.of(c));
        when(candidatureRepository.findByOffreAndEtudiant(offre, etudiant)).thenReturn(Optional.of(c));
        when(candidatureRepository.findByOffreOrderByDateCandidatureAscIdAsc(offre)).thenReturn(List.of(c));
        assertThat(service.listerPourEtudiant(etudiant)).containsExactly(c);
        assertThat(service.trouverPourOffre(offre, etudiant)).contains(c);
        assertThat(service.compterActives(etudiant)).isEqualTo(1);
        assertThat(service.listerPourOffre(offre, tuteur)).containsExactly(c);
        assertThatThrownBy(() -> service.listerPourOffre(offre, tuteurAutre)).isInstanceOf(AccesRefuseException.class);
        service.historique(c);
        verify(historiqueService).lister(TypeObjet.CANDIDATURE, c.getId());
        verify(historiqueService, never()).lister(TypeObjet.OFFRE, offre.getId());
    }
}
