package fr.stageflow.service;

import fr.stageflow.Fabrique;
import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.Utilisateur;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("unitaire")
class ControleAccesTest {

    private final ControleAcces acces = new ControleAcces();
    private final Filiere info = Fabrique.filiere("INFO");
    private final Filiere gea = Fabrique.filiere("GEA");
    private final Entreprise acme = Fabrique.entreprise("ACME");
    private final Entreprise globex = Fabrique.entreprise("GLOBEX");
    private final Utilisateur tuteurAcme = Fabrique.tuteur(acme);
    private final Offre offreInfo = Fabrique.offre(tuteurAcme, info, 1);

    @Test
    void exigerRole() {
        assertThatCode(() -> acces.exigerRole(tuteurAcme, Role.TUTEUR)).doesNotThrowAnyException();
        assertThatThrownBy(() -> acces.exigerRole(tuteurAcme, Role.ETUDIANT)).isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> acces.exigerRole(null, Role.ETUDIANT)).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void unTuteurNAccedeQuAuxOffresDeSonEntreprise() {
        assertThatCode(() -> acces.exigerTuteurDeOffre(Fabrique.tuteur(acme), offreInfo)).doesNotThrowAnyException();
        assertThatThrownBy(() -> acces.exigerTuteurDeOffre(Fabrique.tuteur(globex), offreInfo))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void unResponsableNAccedeQuAuxOffresDeSaFiliere() {
        assertThatCode(() -> acces.exigerResponsableDeOffre(Fabrique.responsable(info), offreInfo))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> acces.exigerResponsableDeOffre(Fabrique.responsable(gea), offreInfo))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void unEtudiantNeVoitQueLesOffresPublieesDeSaFiliere() {
        Utilisateur etudiantInfo = Fabrique.etudiant(info);
        assertThatThrownBy(() -> acces.exigerOffreVisibleParEtudiant(etudiantInfo, offreInfo, Fabrique.AUJOURDHUI))
                .isInstanceOf(AccesRefuseException.class);
        Offre publiee = Fabrique.offrePubliee(tuteurAcme, info, 1);
        assertThatCode(() -> acces.exigerOffreVisibleParEtudiant(etudiantInfo, publiee, Fabrique.AUJOURDHUI)).doesNotThrowAnyException();
        assertThatThrownBy(() -> acces.exigerOffreVisibleParEtudiant(Fabrique.etudiant(gea), publiee, Fabrique.AUJOURDHUI))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void uneOffreDontLaDateLimiteEstPasseeNEstPlusVisibleParLEtudiant() {
        Utilisateur etudiantInfo = Fabrique.etudiant(info);
        Offre publiee = Fabrique.offrePubliee(tuteurAcme, info, 1);
        // visible jusqu'à la date limite incluse
        assertThatCode(() -> acces.exigerOffreVisibleParEtudiant(etudiantInfo, publiee, Fabrique.DATE_LIMITE))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> acces.exigerOffreVisibleParEtudiant(etudiantInfo, publiee,
                Fabrique.DATE_LIMITE.plusDays(1))).isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void unEtudiantNAccedeQuASesCandidatures() {
        Utilisateur alice = Fabrique.etudiant(info);
        Candidature c = Fabrique.candidature(offreInfo, alice, StatutCandidature.SOUMISE);
        assertThatCode(() -> acces.exigerAuteurDeCandidature(alice, c)).doesNotThrowAnyException();
        assertThatThrownBy(() -> acces.exigerAuteurDeCandidature(Fabrique.etudiant(info), c))
                .isInstanceOf(AccesRefuseException.class);
    }
}
