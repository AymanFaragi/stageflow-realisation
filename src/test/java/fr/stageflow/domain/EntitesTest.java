package fr.stageflow.domain;

import fr.stageflow.Fabrique;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unit")
class EntitesTest {

    private final Filiere info = Fabrique.filiere("INFO");
    private final Filiere gea = Fabrique.filiere("GEA");
    private final Entreprise entreprise = Fabrique.entreprise("ACME");
    private final Utilisateur tuteur = Fabrique.tuteur(entreprise);

    @Test
    void uneOffreCreeeEstEnBrouillonEtRattacheeALEntrepriseDuTuteur() {
        Offre offre = Fabrique.offre(tuteur, info, 2);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getEntreprise()).isSameAs(entreprise);
        assertThat(offre.getCreateur()).isSameAs(tuteur);
        assertThat(offre.getPostesRestants()).isEqualTo(2);
    }

    @Test
    void uneOffreNonBrouillonNEstPasModifiable() {
        Offre offre = Fabrique.offre(tuteur, info, 1);
        offre.passerA(StatutOffre.SOUMISE);
        assertThatThrownBy(() -> offre.definirContenu("t", "d", info, 1, "l", 1, Fabrique.DATE_LIMITE))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void laDateLimiteEstIncluse() {
        Offre offre = Fabrique.offrePubliee(tuteur, info, 1);
        LocalDate limite = Fabrique.DATE_LIMITE;
        assertThat(offre.getDateLimite()).isEqualTo(limite);
        assertThat(offre.dateLimiteDepassee(limite.minusDays(1))).isFalse();
        assertThat(offre.dateLimiteDepassee(limite)).isFalse();
        assertThat(offre.dateLimiteDepassee(limite.plusDays(1))).isTrue();
        assertThat(offre.ouverteAuxCandidatures(limite)).isTrue();
        assertThat(offre.ouverteAuxCandidatures(limite.plusDays(1))).isFalse();
    }

    @Test
    void seuleUneOffrePublieeEstOuverteAuxCandidatures() {
        Offre brouillon = Fabrique.offre(tuteur, info, 1);
        assertThat(brouillon.ouverteAuxCandidatures(Fabrique.MAINTENANT.toLocalDate())).isFalse();
        Offre sansDate = Fabrique.offrePubliee(tuteur, info, 1, null);
        assertThat(sansDate.dateLimiteDepassee(LocalDate.MAX)).isFalse();
        assertThat(sansDate.ouverteAuxCandidatures(Fabrique.MAINTENANT.toLocalDate())).isTrue();
    }

    @Test
    void passageInterditLeveUneException() {
        Offre offre = Fabrique.offre(tuteur, info, 1);
        assertThatThrownBy(() -> offre.passerA(StatutOffre.PUBLIEE))
                .isInstanceOf(TransitionInterditeException.class)
                .hasMessageContaining("Brouillon").hasMessageContaining("Publiée");
    }

    @Test
    void attributionDesPostes() {
        Offre offre = Fabrique.offrePubliee(tuteur, info, 2);
        offre.attribuerPoste();
        assertThat(offre.tousPostesAttribues()).isFalse();
        offre.attribuerPoste();
        assertThat(offre.tousPostesAttribues()).isTrue();
        assertThat(offre.getPostesRestants()).isZero();
        assertThatThrownBy(offre::attribuerPoste).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void attributionImpossibleSurOffreNonPubliee() {
        Offre offre = Fabrique.offre(tuteur, info, 1);
        assertThatThrownBy(offre::attribuerPoste).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void candidatureSuitSesTransitions() {
        Candidature c = Fabrique.candidature(Fabrique.offrePubliee(tuteur, info, 1), Fabrique.etudiant(info));
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(c.estActive()).isTrue();
        assertThat(c.passerA(StatutCandidature.EN_ETUDE)).isEqualTo(StatutCandidature.SOUMISE);
        c.passerA(StatutCandidature.REFUSEE);
        assertThat(c.estActive()).isFalse();
        assertThatThrownBy(() -> c.passerA(StatutCandidature.RETENUE))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void appartenanceFiliereEtEntreprise() {
        Utilisateur etudiant = Fabrique.etudiant(info);
        assertThat(etudiant.appartientAFiliere(info)).isTrue();
        assertThat(etudiant.appartientAFiliere(gea)).isFalse();
        assertThat(etudiant.appartientAEntreprise(entreprise)).isFalse();
        assertThat(tuteur.appartientAEntreprise(entreprise)).isTrue();
        assertThat(tuteur.appartientAFiliere(info)).isFalse();
        assertThat(tuteur.aLeRole(Role.TUTEUR)).isTrue();
        assertThat(etudiant.getNomComplet()).isEqualTo("Eva Test");
    }

    @Test
    void historiqueAfficheLesLibelles() {
        HistoriqueStatut creation = new HistoriqueStatut(TypeObjet.OFFRE, 1L, null, StatutOffre.BROUILLON,
                tuteur, Fabrique.MAINTENANT, null);
        assertThat(creation.getLibelleAncienStatut()).isEqualTo("—");
        assertThat(creation.getLibelleNouveauStatut()).isEqualTo("Brouillon");

        HistoriqueStatut changement = new HistoriqueStatut(TypeObjet.CANDIDATURE, 2L, StatutCandidature.SOUMISE,
                StatutCandidature.EN_ETUDE, tuteur, Fabrique.MAINTENANT, "ok");
        assertThat(changement.getLibelleAncienStatut()).isEqualTo("Soumise");
        assertThat(changement.getLibelleNouveauStatut()).isEqualTo("En étude");
        assertThat(changement.getAncienStatut()).isEqualTo("SOUMISE");
        assertThat(changement.getCommentaire()).isEqualTo("ok");
    }
}
