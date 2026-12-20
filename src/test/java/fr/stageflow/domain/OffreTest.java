package fr.stageflow.domain;

import fr.stageflow.Fabrique;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unitaire")
class OffreTest {

    private Filiere filiere;
    private Utilisateur tuteur;

    @BeforeEach
    void preparer() {
        filiere = Fabrique.filiere("INFO");
        tuteur = Fabrique.tuteur(Fabrique.entreprise("ACME"));
    }

    @Test
    void uneOffreCreeeEstEnBrouillonEtRattacheeALEntrepriseDuTuteur() {
        Offre offre = Fabrique.offre(tuteur, filiere, 2);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getEntreprise()).isEqualTo(tuteur.getEntreprise());
        assertThat(offre.getAuteur()).isEqualTo(tuteur);
        assertThat(offre.getPostesRestants()).isEqualTo(2);
    }

    @Test
    void seulUnBrouillonEstModifiable() {
        Offre offre = Fabrique.offre(tuteur, filiere, 1);
        offre.soumettre();
        assertThatThrownBy(() -> offre.modifier("T", "D", filiere, 5, "Paris", 1))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void leRefusRemetEnBrouillonAvecMotifEtLaSoumissionEfface() {
        Offre offre = Fabrique.offre(tuteur, filiere, 1);
        offre.soumettre();
        StatutOffre ancien = offre.refuser("Trop vague");
        assertThat(ancien).isEqualTo(StatutOffre.SOUMISE);
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.BROUILLON);
        assertThat(offre.getMotifRefus()).isEqualTo("Trop vague");
        offre.soumettre();
        assertThat(offre.getMotifRefus()).isNull();
    }

    @Test
    void onNeRefuseQuUneOffreSoumise() {
        Offre offre = Fabrique.offrePubliee(tuteur, filiere, 1);
        assertThatThrownBy(() -> offre.refuser("non")).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void onNePublieQuUneOffreSoumise() {
        Offre offre = Fabrique.offre(tuteur, filiere, 1);
        assertThatThrownBy(() -> offre.changerStatut(StatutOffre.PUBLIEE))
                .isInstanceOf(TransitionInterditeException.class)
                .hasMessageContaining("Brouillon");
    }

    @Test
    void lOffreDevientPourvueQuandTousLesPostesSontAttribues() {
        Offre offre = Fabrique.offrePubliee(tuteur, filiere, 2);
        assertThat(offre.attribuerPoste()).isFalse();
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(offre.attribuerPoste()).isTrue();
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(offre.getPostesAttribues()).isEqualTo(2);
        assertThatThrownBy(offre::attribuerPoste).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void onNAttribuePasDePosteSurUneOffreNonPubliee() {
        Offre offre = Fabrique.offre(tuteur, filiere, 1);
        assertThatThrownBy(offre::attribuerPoste).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void egaliteDesEntitesFondeeSurLIdentifiant() {
        Filiere sansId = new Filiere("X", "X");
        assertThat(sansId).isNotEqualTo(new Filiere("X", "X")).isEqualTo(sansId);
        assertThat(filiere).isNotEqualTo(Fabrique.filiere("INFO")).hasSameHashCodeAs(Fabrique.filiere("A"));
        assertThat(tuteur.getEntreprise()).isNotEqualTo("ACME");
        assertThat(tuteur.getNomComplet()).isEqualTo("Prénom Tuteur");
        assertThat(tuteur.aLeRole(Role.TUTEUR)).isTrue();
    }
}
