package fr.stageflow.service;

import fr.stageflow.Fabrique;
import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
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
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("unitaire")
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CandidatureServiceTest {

    @Mock
    private CandidatureRepository candidatures;
    @Mock
    private OffreRepository offres;
    @Mock
    private HistoriqueService historique;

    private CandidatureService service;
    private Filiere info;
    private Utilisateur tuteur;
    private Utilisateur etudiant;
    private Offre offre;

    @BeforeEach
    void preparer() {
        service = new CandidatureService(candidatures, offres, historique, new ControleAcces(),
                Clock.fixed(Fabrique.MAINTENANT, ZoneOffset.UTC));
        info = Fabrique.filiere("INFO");
        tuteur = Fabrique.tuteur(Fabrique.entreprise("ACME"));
        etudiant = Fabrique.etudiant(info);
        offre = Fabrique.offrePubliee(tuteur, info, 1);
        when(offres.findById(offre.getId())).thenReturn(Optional.of(offre));
        when(candidatures.save(any(Candidature.class))).thenAnswer(i -> Fabrique.avecId(i.getArgument(0)));
    }

    private Candidature enregistrer(Candidature c) {
        when(candidatures.findById(c.getId())).thenReturn(Optional.of(c));
        return c;
    }

    // ----- EF-06 / RG-03 -----

    @Test
    void candidaterAUneOffrePublieeDeSaFiliere() {
        Candidature c = service.candidater(etudiant, offre.getId(), "  Ma lettre ");
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(c.getLettreMotivation()).isEqualTo("Ma lettre");
        assertThat(c.getDateDepot()).isEqualTo(Fabrique.MAINTENANT);
        verify(historique).tracerCandidature(eq(c), isNull(), eq(etudiant), anyString());
    }

    @Test
    void candidaterHorsDeSaFiliereEstRefuse() {
        Utilisateur autre = Fabrique.etudiant(Fabrique.filiere("GEA"));
        Long id = offre.getId();
        assertThatThrownBy(() -> service.candidater(autre, id, "L")).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void candidaterAUneOffreNonPublieeEstRefuse() {
        Offre brouillon = Fabrique.offre(tuteur, info, 1);
        when(offres.findById(brouillon.getId())).thenReturn(Optional.of(brouillon));
        Long id = brouillon.getId();
        assertThatThrownBy(() -> service.candidater(etudiant, id, "L"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("publiée");
    }

    // ----- Date limite de candidature -----

    @Test
    void candidaterApresLaDateLimiteEstRefuse() {
        Offre expiree = Fabrique.offreExpiree(tuteur, info, 1);
        when(offres.findById(expiree.getId())).thenReturn(Optional.of(expiree));
        Long id = expiree.getId();
        assertThatThrownBy(() -> service.candidater(etudiant, id, "L"))
                .isInstanceOf(CandidaturesClosesException.class).hasMessageContaining("date limite");
        verify(candidatures, never()).save(any());
    }

    @Test
    void candidaterLeJourDeLaDateLimiteEstAccepte() {
        Offre derniereJournee = Fabrique.offre(tuteur, info, 1);
        derniereJournee.modifier("T", "D", info, 4, "Lyon", 1, Fabrique.AUJOURDHUI);
        derniereJournee.soumettre(Fabrique.AUJOURDHUI);
        derniereJournee.publier(Fabrique.AUJOURDHUI);
        when(offres.findById(derniereJournee.getId())).thenReturn(Optional.of(derniereJournee));
        assertThat(service.candidater(etudiant, derniereJournee.getId(), "L").getStatut())
                .isEqualTo(StatutCandidature.SOUMISE);
    }

    @Test
    void lesCandidaturesDejaDeposeesSontTraiteesApresLaDateLimite() {
        Offre expiree = Fabrique.offreExpiree(tuteur, info, 1);
        Candidature c = enregistrer(Fabrique.candidature(expiree, etudiant, StatutCandidature.SOUMISE));
        service.passerEnEtude(tuteur, c.getId());
        service.retenir(tuteur, c.getId());
        service.accepter(etudiant, c.getId());
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(expiree.getStatut()).isEqualTo(StatutOffre.POURVUE);

        Candidature retrait = enregistrer(Fabrique.candidature(Fabrique.offreExpiree(tuteur, info, 1),
                Fabrique.etudiant(info), StatutCandidature.EN_ETUDE));
        service.retirer(retrait.getEtudiant(), retrait.getId());
        assertThat(retrait.getStatut()).isEqualTo(StatutCandidature.RETIREE);
    }

    @Test
    void lettreObligatoireEtLimitee() {
        Long id = offre.getId();
        assertThatThrownBy(() -> service.candidater(etudiant, id, "  ")).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> service.candidater(etudiant, id, null)).isInstanceOf(RegleMetierException.class);
        String tropLongue = "a".repeat(5001);
        assertThatThrownBy(() -> service.candidater(etudiant, id, tropLongue)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void uneSeuleCandidatureParOffre() {
        when(candidatures.existsByOffreAndEtudiant(offre, etudiant)).thenReturn(true);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.candidater(etudiant, id, "L"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("déjà candidaté");
        verify(candidatures, never()).save(any());
    }

    @Test
    void auPlusCinqCandidaturesActives() {
        when(candidatures.countByEtudiantAndStatutIn(etudiant, StatutCandidature.actifs())).thenReturn(5L);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.candidater(etudiant, id, "L"))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("5");
    }

    @Test
    void quatreCandidaturesActivesPermettentUneCinquieme() {
        when(candidatures.countByEtudiantAndStatutIn(etudiant, StatutCandidature.actifs())).thenReturn(4L);
        assertThat(service.candidater(etudiant, offre.getId(), "L")).isNotNull();
    }

    @Test
    void unEtudiantDejaPlaceNeCandidatePlus() {
        when(candidatures.existsByEtudiantAndStatut(etudiant, StatutCandidature.ACCEPTEE)).thenReturn(true);
        Long id = offre.getId();
        assertThatThrownBy(() -> service.candidater(etudiant, id, "L")).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void seulUnEtudiantCandidate() {
        Long id = offre.getId();
        assertThatThrownBy(() -> service.candidater(tuteur, id, "L")).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.candidater(etudiant, 9999L, "L"))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    // ----- EF-07 -----

    @Test
    void parcoursDuTuteur() {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, StatutCandidature.SOUMISE));
        service.passerEnEtude(tuteur, c.getId());
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.EN_ETUDE);
        service.retenir(tuteur, c.getId());
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.RETENUE);
        verify(historique).tracerCandidature(c, StatutCandidature.EN_ETUDE, tuteur, null);
    }

    @Test
    void refusParLeTuteur() {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, StatutCandidature.EN_ETUDE));
        service.refuser(tuteur, c.getId());
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.REFUSEE);
    }

    @Test
    void onNeRetientPasUneCandidatureSoumise() {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, StatutCandidature.SOUMISE));
        Long id = c.getId();
        assertThatThrownBy(() -> service.retenir(tuteur, id)).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> service.refuser(tuteur, id)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void onNeRetientPasSurUneOffrePourvue() {
        Offre pleine = Fabrique.offrePubliee(tuteur, info, 1);
        pleine.attribuerPoste();
        Candidature c = enregistrer(Fabrique.candidature(pleine, etudiant, StatutCandidature.EN_ETUDE));
        Long id = c.getId();
        assertThatThrownBy(() -> service.retenir(tuteur, id)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unTuteurDUneAutreEntrepriseNeTraitePasLaCandidature() {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, StatutCandidature.SOUMISE));
        Utilisateur autre = Fabrique.tuteur(Fabrique.entreprise("GLOBEX"));
        Long id = c.getId();
        assertThatThrownBy(() -> service.passerEnEtude(autre, id)).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.candidaturesDeOffre(autre, offre)).isInstanceOf(AccesRefuseException.class);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
    }

    // ----- EF-09 -----

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"SOUMISE", "EN_ETUDE"})
    void retirerTantQueNonRetenue(StatutCandidature statut) {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, statut));
        service.retirer(etudiant, c.getId());
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.RETIREE);
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = {"RETENUE", "REFUSEE", "ACCEPTEE", "RETIREE"})
    void retraitImpossibleSinon(StatutCandidature statut) {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, statut));
        Long id = c.getId();
        assertThatThrownBy(() -> service.retirer(etudiant, id)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unEtudiantNeRetirePasLaCandidatureDUnAutre() {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, StatutCandidature.SOUMISE));
        Utilisateur autre = Fabrique.etudiant(info);
        Long id = c.getId();
        assertThatThrownBy(() -> service.retirer(autre, id)).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> service.consulterPourEtudiant(autre, id)).isInstanceOf(AccesRefuseException.class);
    }

    // ----- EF-08 -----

    @Test
    void accepterRetireLesAutresCandidaturesEtPourvoitLOffre() {
        Candidature retenue = enregistrer(Fabrique.candidature(offre, etudiant, StatutCandidature.RETENUE));
        Offre autreOffre = Fabrique.offrePubliee(tuteur, info, 2);
        Candidature autre = Fabrique.candidature(autreOffre, etudiant, StatutCandidature.EN_ETUDE);
        Candidature concurrente = Fabrique.candidature(offre, Fabrique.etudiant(info), StatutCandidature.SOUMISE);
        when(candidatures.findByEtudiantAndStatutIn(etudiant, StatutCandidature.actifs()))
                .thenReturn(List.of(retenue, autre));
        when(candidatures.findByOffreAndStatutIn(offre, StatutCandidature.actifs()))
                .thenReturn(List.of(concurrente));

        service.accepter(etudiant, retenue.getId());

        assertThat(retenue.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(autre.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(offre.getPostesAttribues()).isEqualTo(1);
        assertThat(concurrente.getStatut()).isEqualTo(StatutCandidature.REFUSEE);
        verify(historique).tracerOffre(eq(offre), eq(StatutOffre.PUBLIEE), eq(etudiant), anyString());
        verify(historique).tracerCandidature(eq(autre), eq(StatutCandidature.EN_ETUDE), eq(etudiant), anyString());
    }

    @Test
    void accepterSansPourvoirQuandIlResteDesPostes() {
        Offre deuxPostes = Fabrique.offrePubliee(tuteur, info, 2);
        Candidature retenue = enregistrer(Fabrique.candidature(deuxPostes, etudiant, StatutCandidature.RETENUE));
        when(candidatures.findByEtudiantAndStatutIn(etudiant, StatutCandidature.actifs())).thenReturn(List.of());
        service.accepter(etudiant, retenue.getId());
        assertThat(deuxPostes.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(deuxPostes.getPostesRestants()).isEqualTo(1);
        verify(candidatures, never()).findByOffreAndStatutIn(any(), any());
    }

    @Test
    void onNAccepteQuUneCandidatureRetenue() {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, StatutCandidature.EN_ETUDE));
        Long id = c.getId();
        assertThatThrownBy(() -> service.accepter(etudiant, id)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void onNAcceptePasSurUneOffreDejaPourvue() {
        Offre pleine = Fabrique.offrePubliee(tuteur, info, 1);
        pleine.attribuerPoste();
        Candidature c = enregistrer(Fabrique.candidature(pleine, etudiant, StatutCandidature.RETENUE));
        Long id = c.getId();
        assertThatThrownBy(() -> service.accepter(etudiant, id)).isInstanceOf(RegleMetierException.class);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.RETENUE);
    }

    @Test
    void consultations() {
        Candidature c = enregistrer(Fabrique.candidature(offre, etudiant, StatutCandidature.SOUMISE));
        assertThat(service.consulterPourTuteur(tuteur, c.getId())).isSameAs(c);
        assertThat(service.consulterPourEtudiant(etudiant, c.getId())).isSameAs(c);
        when(candidatures.findByOffreAndEtudiant(offre, etudiant)).thenReturn(Optional.of(c));
        assertThat(service.candidatureSurOffre(etudiant, offre)).isSameAs(c);
        when(candidatures.findByEtudiantOrderByDateDepotDesc(etudiant)).thenReturn(List.of(c));
        assertThat(service.mesCandidatures(etudiant)).containsExactly(c);
        when(candidatures.findByOffreOrderByDateDepotAsc(offre)).thenReturn(List.of(c));
        assertThat(service.candidaturesDeOffre(tuteur, offre)).containsExactly(c);
        assertThatThrownBy(() -> service.consulterPourEtudiant(etudiant, 777L))
                .isInstanceOf(RessourceIntrouvableException.class);
        assertThatThrownBy(() -> service.mesCandidatures(tuteur)).isInstanceOf(AccesRefuseException.class);
    }
}
