package fr.stageflow.domaine;

import static fr.stageflow.domaine.StatutCandidature.ACCEPTEE;
import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutCandidature.REFUSEE;
import static fr.stageflow.domaine.StatutCandidature.RETENUE;
import static fr.stageflow.domaine.StatutCandidature.RETIREE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.test.util.ReflectionTestUtils;

class AcceptationTest {

    private static final Instant ENVOI = Instant.parse("2026-12-10T09:00:00Z");
    private static final Instant ACCEPTATION = Instant.parse("2026-12-14T10:15:00Z");

    private final Filiere informatique = avecId(new Filiere("Informatique"), 1L);
    private final Entreprise novatek = avecId(new Entreprise("Novatek"), 3L);
    private final Utilisateur lina = etudiant(20L, "lina.morel", "Lina");
    private final Utilisateur ines = etudiant(21L, "ines.caron", "Inès");
    private final Utilisateur hugo = etudiant(22L, "hugo.bernard", "Hugo");
    private final Utilisateur noe = etudiant(23L, "noe.lambert", "Noé");
    private final Utilisateur paul =
            new Utilisateur("paul.garnier", "Paul", "Garnier", "hache", Role.TUTEUR, null, novatek);

    private long prochainId = 100;

    @Test
    @DisplayName("CA-06.1 – T-06.1 : Lina accepte ; ses autres candidatures actives sont retirées automatiquement")
    void accepteEtRetireLesAutres() {
        Offre java = offre(2);
        Candidature acceptee = dans(lina, java, RETENUE);
        Candidature soumise = dans(lina, offre(1), SOUMISE);
        Candidature enEtude = dans(lina, offre(1), EN_ETUDE);
        Candidature retenue = dans(lina, offre(1), RETENUE);
        List<Candidature> deLina = List.of(acceptee, soumise, enEtude, retenue);

        acceptee.accepter(deLina, List.of(acceptee), ACCEPTATION);

        assertThat(acceptee.getStatut()).isEqualTo(ACCEPTEE);
        verifierDerniereLigne(acceptee, RETENUE, ACCEPTEE, false);
        verifierDerniereLigne(soumise, SOUMISE, RETIREE, true);
        verifierDerniereLigne(enEtude, EN_ETUDE, RETIREE, true);
        verifierDerniereLigne(retenue, RETENUE, RETIREE, true);
        assertThat(java.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(java.getHistorique()).isEmpty();
    }

    @Test
    @DisplayName("CA-06.1 – T-06.2 : les candidatures finales de Lina et celles des autres sur une offre non pleine "
            + "ne changent pas")
    void laisseLesAutresIntactes() {
        Offre java = offre(2);
        Candidature acceptee = dans(lina, java, RETENUE);
        Candidature refusee = dans(lina, offre(1), REFUSEE);
        Candidature retiree = dans(lina, offre(1), RETIREE);
        Candidature deHugo = dans(hugo, java, RETENUE);
        Candidature deInes = dans(ines, java, SOUMISE);
        List<Candidature> intactes = List.of(refusee, retiree, deHugo, deInes);
        List<Integer> lignes = intactes.stream().map(c -> c.getHistorique().size()).toList();

        acceptee.accepter(List.of(acceptee, refusee, retiree), List.of(acceptee, deHugo, deInes), ACCEPTATION);

        assertThat(intactes).extracting(Candidature::getStatut).containsExactly(REFUSEE, RETIREE, RETENUE, SOUMISE);
        assertThat(intactes.stream().map(c -> c.getHistorique().size()).toList()).isEqualTo(lignes);
    }

    @Test
    @DisplayName("CA-06.2 – T-06.3 : le dernier poste d'un poste unique pourvoit l'offre et refuse les autres actives")
    void pourvoitLOffreDUnPoste() {
        Offre unPoste = offre(1);
        Candidature deLina = dans(lina, unPoste, RETENUE);
        Candidature deInes = dans(ines, unPoste, RETENUE);
        Candidature deHugo = dans(hugo, unPoste, EN_ETUDE);
        Candidature deNoe = dans(noe, unPoste, SOUMISE);
        Candidature refusee = dans(etudiant(24L, "sacha.petit", "Sacha"), unPoste, REFUSEE);
        int lignesRefusee = refusee.getHistorique().size();

        deLina.accepter(List.of(deLina), List.of(deLina, deInes, deHugo, deNoe, refusee), ACCEPTATION);

        assertThat(deLina.getStatut()).isEqualTo(ACCEPTEE);
        verifierPourvue(unPoste);
        verifierDerniereLigne(deInes, RETENUE, REFUSEE, true);
        verifierDerniereLigne(deHugo, EN_ETUDE, REFUSEE, true);
        verifierDerniereLigne(deNoe, SOUMISE, REFUSEE, true);
        assertThat(refusee.getHistorique()).hasSize(lignesRefusee);
    }

    @Test
    @DisplayName("CA-06.2 – T-06.3 : sur 2 postes, le premier laisse l'offre publiée, le second la pourvoit")
    void pourvoitAuSecondPoste() {
        Offre deuxPostes = offre(2);
        Candidature deNoe = dans(noe, deuxPostes, RETENUE);
        Candidature deLina = dans(lina, deuxPostes, RETENUE);
        Candidature deHugo = dans(hugo, deuxPostes, EN_ETUDE);
        List<Candidature> deLOffre = List.of(deNoe, deLina, deHugo);

        deNoe.accepter(List.of(deNoe), deLOffre, ACCEPTATION);
        assertThat(deuxPostes.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(deHugo.getStatut()).isEqualTo(EN_ETUDE);

        deLina.accepter(List.of(deLina), deLOffre, ACCEPTATION);
        verifierPourvue(deuxPostes);
        assertThat(deNoe.getStatut()).isEqualTo(ACCEPTEE);
        verifierDerniereLigne(deHugo, EN_ETUDE, REFUSEE, true);
    }

    @ParameterizedTest
    @EnumSource(value = StatutCandidature.class, names = "RETENUE", mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("CA-06.3 – T-06.4 : seule une candidature retenue peut être acceptée")
    void refuseUneCandidatureNonRetenue(StatutCandidature statut) {
        Offre java = offre(2);
        Candidature candidature = dans(lina, java, statut);
        Candidature autre = dans(lina, offre(1), SOUMISE);

        verifierRefus(candidature, List.of(candidature, autre), List.of(candidature), java);

        assertThat(autre.getStatut()).isEqualTo(SOUMISE);
    }

    @Test
    @DisplayName("CA-06.3 – T-06.5 : Lina, qui a déjà accepté un stage, ne peut en accepter un autre (D-06)")
    void refuseUnSecondStage() {
        Offre java = offre(2);
        Candidature retenue = dans(lina, java, RETENUE);
        Candidature dejaAcceptee = dans(lina, offre(1), ACCEPTEE);
        List<Candidature> deLina = List.of(retenue, dejaAcceptee);
        List<Candidature> deLOffre = List.of(retenue);

        assertThatThrownBy(() -> retenue.accepter(deLina, deLOffre, ACCEPTATION))
                .isInstanceOf(RegleNonRespecteeException.class).hasMessageContaining("déjà accepté");
        assertThat(retenue.getStatut()).isEqualTo(RETENUE);
    }

    @Test
    @DisplayName("CA-06.3 – T-06.5 : une offre pourvue ou sans poste libre refuse l'acceptation (I-08)")
    void refuseSansPosteLibre() {
        Offre pourvue = offre(1);
        Candidature surPourvue = dans(lina, pourvue, RETENUE);
        ReflectionTestUtils.setField(pourvue, "statut", StatutOffre.POURVUE);
        List<Candidature> seule = List.of(surPourvue);
        assertThatThrownBy(() -> surPourvue.accepter(seule, seule, ACCEPTATION))
                .isInstanceOf(RegleNonRespecteeException.class).hasMessageContaining("pourvue");

        Offre pleine = offre(1);
        Candidature deNoe = dans(noe, pleine, ACCEPTEE);
        Candidature deLina = dans(lina, pleine, RETENUE);
        verifierRefus(deLina, List.of(deLina), List.of(deNoe, deLina), pleine);
        assertThat(deNoe.getStatut()).isEqualTo(ACCEPTEE);
    }

    @Test
    @DisplayName("CA-06.3 – T-06.6 : un étudiant qui a accepté un stage ne peut plus candidater (D-06)")
    void empecheDeCandidaterApresUnStage() {
        Candidature acceptee = dans(lina, offre(1), ACCEPTEE);
        Offre autre = offre(2);

        assertThat(Candidature.empechement(lina, autre, List.of(acceptee))).hasValueSatisfying(
                raison -> assertThat(raison).contains("déjà accepté un stage"));
        List<Candidature> precedentes = List.of(acceptee);
        assertThatThrownBy(() -> Candidature.envoyer(lina, autre, "Lettre", precedentes, ENVOI))
                .isInstanceOf(RegleNonRespecteeException.class);
    }

    private void verifierRefus(Candidature candidature, List<Candidature> deLEtudiant, List<Candidature> deLOffre,
            Offre offre) {
        StatutCandidature avant = candidature.getStatut();
        List<ChangementCandidature> lignes = List.copyOf(candidature.getHistorique());

        assertThatThrownBy(() -> candidature.accepter(deLEtudiant, deLOffre, ACCEPTATION))
                .isInstanceOf(RegleNonRespecteeException.class);

        assertThat(candidature.getStatut()).isEqualTo(avant);
        assertThat(candidature.getHistorique()).containsExactlyElementsOf(lignes);
        assertThat(offre.getHistorique()).isEmpty();
    }

    private void verifierPourvue(Offre offre) {
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(offre.getHistorique()).singleElement().satisfies(ligne -> {
            assertThat(ligne.getAuteur()).isSameAs(lina);
            assertThat(ligne.getDateHeure()).isEqualTo(ACCEPTATION);
            assertThat(ligne.getAncienStatut()).isEqualTo(StatutOffre.PUBLIEE);
            assertThat(ligne.getNouveauStatut()).isEqualTo(StatutOffre.POURVUE);
            assertThat(ligne.isAutomatique()).isTrue();
        });
    }

    private void verifierDerniereLigne(Candidature candidature, StatutCandidature ancien,
            StatutCandidature nouveau, boolean automatique) {
        assertThat(candidature.getStatut()).isEqualTo(nouveau);
        assertThat(candidature.getHistorique()).last().satisfies(ligne -> {
            assertThat(ligne.getAuteur()).isSameAs(lina);
            assertThat(ligne.getDateHeure()).isEqualTo(ACCEPTATION);
            assertThat(ligne.getAncienStatut()).isEqualTo(ancien);
            assertThat(ligne.getNouveauStatut()).isEqualTo(nouveau);
            assertThat(ligne.isAutomatique()).isEqualTo(automatique);
        });
    }

    /** Soumise, en étude, retenue et refusée sont atteintes par les vraies actions ; les autres sont écrites. */
    private Candidature dans(Utilisateur etudiant, Offre offre, StatutCandidature statut) {
        Candidature candidature = avecId(Candidature.envoyer(etudiant, offre, "Lettre", new ArrayList<>(), ENVOI),
                prochainId++);
        switch (statut) {
            case SOUMISE -> {
                // Statut de l'envoi.
            }
            case EN_ETUDE -> candidature.mettreEnEtude(paul, ENVOI);
            case RETENUE -> {
                candidature.mettreEnEtude(paul, ENVOI);
                candidature.retenir(paul, ENVOI);
            }
            case REFUSEE -> {
                candidature.mettreEnEtude(paul, ENVOI);
                candidature.refuser(paul, ENVOI);
            }
            default -> ReflectionTestUtils.setField(candidature, "statut", statut);
        }
        return candidature;
    }

    private Offre offre(int postes) {
        return avecId(new Offre(new ContenuOffre("Offre " + prochainId, "Projet", 12, "Orléans", postes),
                informatique, novatek, StatutOffre.PUBLIEE), prochainId++);
    }

    private Utilisateur etudiant(Long id, String identifiant, String prenom) {
        return avecId(new Utilisateur(identifiant, prenom, "Nom", "hache", Role.ETUDIANT, informatique, null), id);
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
