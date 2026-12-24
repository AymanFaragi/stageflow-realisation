package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
import fr.stageflow.persistance.ReferencesCandidature;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

class AcceptationServiceTest {

    private static final Long OFFRE = 10L;
    private static final Long ACCEPTEE = 5L;

    private final CandidatureRepository candidatures = mock(CandidatureRepository.class);
    private final OffreRepository offres = mock(OffreRepository.class);
    private final UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);
    private final CandidatureService service = new CandidatureService(candidatures, offres, utilisateurs);

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Entreprise novatek = avecId(new Entreprise("Novatek"), 3L);
    private final Utilisateur lina = avecId(
            new Utilisateur("lina.morel", "Lina", "Morel", "hache", Role.ETUDIANT, informatique, null), 20L);
    private final Utilisateur paul = avecId(
            new Utilisateur("paul.garnier", "Paul", "Garnier", "hache", Role.TUTEUR, null, novatek), 30L);
    private final UtilisateurConnecte sessionLina = new UtilisateurConnecte(lina);

    @Test
    @DisplayName("CA-06.3 – T-06.7 : accepter une candidature absente donne « introuvable », sans aucun verrou")
    void candidatureAbsente() {
        when(candidatures.findReferencesById(ACCEPTEE)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.accepter(ACCEPTEE, sessionLina))
                .isInstanceOf(ObjetIntrouvableException.class);
        verifierAucunVerrou();
    }

    @Test
    @DisplayName("CA-06.3 – T-06.7 : accepter la candidature d'un autre étudiant est interdit, sans aucun verrou")
    void candidatureDAutrui() {
        ReferencesCandidature deHugo = references(21L);
        when(candidatures.findReferencesById(ACCEPTEE)).thenReturn(Optional.of(deHugo));

        assertThatThrownBy(() -> service.accepter(ACCEPTEE, sessionLina)).isInstanceOf(AccessDeniedException.class);
        verifierAucunVerrou();
    }

    @Test
    @DisplayName("CA-06.1 – T-06.7 : verrous dans l'ordre étudiant, offre, puis candidatures par id croissant (D-16)")
    void verrouilleDansLOrdre() {
        Offre offre = offre(OFFRE);
        Candidature retenue = candidature(ACCEPTEE, offre);
        retenue.mettreEnEtude(paul, Instant.now());
        retenue.retenir(paul, Instant.now());
        Candidature autre3 = candidature(3L, offre(11L));
        Candidature autre9 = candidature(9L, offre(12L));
        ReferencesCandidature deLina = references(20L);
        when(candidatures.findReferencesById(ACCEPTEE)).thenReturn(Optional.of(deLina));
        when(utilisateurs.findVerrouilleById(20L)).thenReturn(Optional.of(lina));
        when(offres.findVerrouilleeById(OFFRE)).thenReturn(Optional.of(offre));
        when(candidatures.findIdsAVerrouiller(eq(ACCEPTEE), eq(20L), eq(OFFRE), any()))
                .thenReturn(new ArrayList<>(List.of(9L, ACCEPTEE, 3L)));
        when(candidatures.findVerrouilleeById(3L)).thenReturn(Optional.of(autre3));
        when(candidatures.findVerrouilleeById(ACCEPTEE)).thenReturn(Optional.of(retenue));
        when(candidatures.findVerrouilleeById(9L)).thenReturn(Optional.of(autre9));
        when(candidatures.findByEtudiantId(20L)).thenReturn(List.of(autre3, retenue, autre9));
        when(candidatures.findByOffreId(OFFRE)).thenReturn(List.of(retenue));

        service.accepter(ACCEPTEE, sessionLina);

        InOrder ordre = inOrder(utilisateurs, offres, candidatures);
        ordre.verify(utilisateurs).findVerrouilleById(20L);
        ordre.verify(offres).findVerrouilleeById(OFFRE);
        ordre.verify(candidatures).findVerrouilleeById(3L);
        ordre.verify(candidatures).findVerrouilleeById(ACCEPTEE);
        ordre.verify(candidatures).findVerrouilleeById(9L);
        ordre.verify(candidatures).findByEtudiantId(20L);
        assertThat(retenue.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(List.of(autre3.getStatut(), autre9.getStatut())).containsOnly(StatutCandidature.RETIREE);
    }

    private void verifierAucunVerrou() {
        verify(utilisateurs, never()).findVerrouilleById(anyLong());
        verify(offres, never()).findVerrouilleeById(anyLong());
        verify(candidatures, never()).findVerrouilleeById(anyLong());
    }

    private ReferencesCandidature references(Long etudiantId) {
        ReferencesCandidature references = mock(ReferencesCandidature.class);
        when(references.getOffreId()).thenReturn(OFFRE);
        when(references.getEtudiantId()).thenReturn(etudiantId);
        return references;
    }

    private Candidature candidature(Long id, Offre offre) {
        return avecId(Candidature.envoyer(lina, offre, "Lettre", List.of(), Instant.now()), id);
    }

    private Offre offre(Long id) {
        return avecId(new Offre(new ContenuOffre("Offre " + id, "Projet", 12, "Orléans", 2), informatique, novatek,
                StatutOffre.PUBLIEE), id);
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
