package fr.stageflow.domain;

import fr.stageflow.Fabrique;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unitaire")
class CandidatureTest {

    private final Filiere filiere = Fabrique.filiere("INFO");
    private final Offre offre = Fabrique.offrePubliee(Fabrique.tuteur(Fabrique.entreprise("ACME")), filiere, 1);
    private final Utilisateur etudiant = Fabrique.etudiant(filiere);

    @Test
    void uneNouvelleCandidatureEstSoumiseEtActive() {
        Candidature c = new Candidature(offre, etudiant, "Lettre", Fabrique.MAINTENANT);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(c.isActive()).isTrue();
        assertThat(c.getLettreMotivation()).isEqualTo("Lettre");
    }

    @Test
    void changementDeStatutRenvoieLAncien() {
        Candidature c = new Candidature(offre, etudiant, "Lettre", Fabrique.MAINTENANT);
        assertThat(c.changerStatut(StatutCandidature.EN_ETUDE)).isEqualTo(StatutCandidature.SOUMISE);
        assertThat(c.getStatut()).isEqualTo(StatutCandidature.EN_ETUDE);
    }

    @Test
    void transitionInterditeRefusee() {
        Candidature c = new Candidature(offre, etudiant, "Lettre", Fabrique.MAINTENANT);
        assertThatThrownBy(() -> c.changerStatut(StatutCandidature.ACCEPTEE))
                .isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(() -> c.changerStatut(null))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void historiqueAfficheDesLibelles() {
        HistoriqueStatut h = new HistoriqueStatut(TypeEntite.CANDIDATURE, 1L, null, "EN_ETUDE", etudiant,
                Fabrique.MAINTENANT, null);
        assertThat(h.getAncienLibelle()).isEqualTo("—");
        assertThat(h.getNouveauLibelle()).isEqualTo("En étude");
        HistoriqueStatut o = new HistoriqueStatut(TypeEntite.OFFRE, 1L, "SOUMISE", "PUBLIEE", etudiant,
                Fabrique.MAINTENANT, "ok");
        assertThat(o.getAncienLibelle()).isEqualTo("Soumise");
        assertThat(o.getNouveauLibelle()).isEqualTo("Publiée");
    }
}
