package fr.stageflow.service;

import fr.stageflow.DonneesTest;
import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.OffreRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Parcours métier complets sur une vraie base H2 (services, JPA, historisation).
 */
@Tag("integration")
@SpringBootTest
@Transactional
class ParcoursMetierIntegrationTest {

    private static final String OFFRE_JAVA = "Développeur Java / Spring";
    private static final String OFFRE_EXPIREE = "Intégrateur web accessible";

    @Autowired
    private OffreService offreService;
    @Autowired
    private CandidatureService candidatureService;
    @Autowired
    private TableauDeBordService tableauDeBordService;
    @Autowired
    private OffreRepository offres;
    @Autowired
    private DonneesTest donnees;

    private LocalDate dansUnMois() {
        return offreService.aujourdhui().plusDays(30);
    }

    @Test
    void lesDonneesDeDemonstrationCouvrentChaqueRoleEtChaqueStatut() {
        assertThat(donnees.utilisateur("etu.alice").getFiliere().getCode()).isEqualTo("INFO");
        assertThat(donnees.utilisateur("etu.emma").getFiliere().getCode()).isEqualTo("GEA");
        assertThat(donnees.utilisateur("tuteur.nebula").getEntreprise().getNom()).isEqualTo("Nébula Logiciels");
        assertThat(donnees.utilisateur("tuteur.comptoir").getEntreprise().getNom())
                .isEqualTo("Comptoir Numérique Durand");
        assertThat(offres.findAll()).extracting(Offre::getStatut)
                .contains(StatutOffre.BROUILLON, StatutOffre.SOUMISE, StatutOffre.PUBLIEE, StatutOffre.POURVUE);
        assertThat(donnees.offre("Chargé de communication").getMotifRefus()).isNotBlank();
    }

    @Test
    void toutesLesOffresDeDemonstrationOntUneDateLimite() {
        assertThat(offres.findAll()).allSatisfy(o -> assertThat(o.getDateLimite()).isNotNull());
        LocalDate aujourdhui = offreService.aujourdhui();
        assertThat(offres.findAll()).filteredOn(o -> o.getStatut() != StatutOffre.PUBLIEE
                        || !o.getTitre().equals(OFFRE_EXPIREE))
                .allSatisfy(o -> assertThat(o.estExpiree(aujourdhui)).as(o.getTitre()).isFalse());
    }

    @Test
    void uneOffrePublieeDeDemonstrationADepasseSaDateLimiteAvecUneCandidatureActive() {
        Offre expiree = donnees.offre(OFFRE_EXPIREE);
        assertThat(expiree.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(expiree.estExpiree(offreService.aujourdhui())).isTrue();
        Candidature alice = donnees.candidature("etu.alice", OFFRE_EXPIREE);
        assertThat(StatutCandidature.actifs()).contains(alice.getStatut());
        // historique cohérent : soumise puis publiée avant la date limite, candidature déposée avant aussi
        assertThat(offreService.historique(expiree)).extracting(HistoriqueStatut::getNouveauStatut)
                .containsExactly("BROUILLON", "SOUMISE", "PUBLIEE");
        assertThat(alice.getDateDepot()).isBefore(expiree.getDateLimite().atStartOfDay()
                .atZone(ZoneId.systemDefault()).toInstant());
    }

    @Test
    void apresLaDateLimiteLOffreDisparaitPourLEtudiantMaisLesCandidaturesSontTraitees() {
        Utilisateur alice = donnees.utilisateur("etu.alice");
        Utilisateur dylan = donnees.utilisateur("etu.dylan");
        Utilisateur tuteur = donnees.utilisateur("tuteur.nebula");
        Utilisateur responsable = donnees.utilisateur("resp.info");
        Offre expiree = donnees.offre(OFFRE_EXPIREE);
        Long id = expiree.getId();

        assertThat(offreService.rechercherPourEtudiant(alice, "", "")).extracting(Offre::getTitre)
                .doesNotContain(OFFRE_EXPIREE);
        assertThat(offreService.rechercherPourEtudiant(alice, "intégrateur", "marseille")).isEmpty();
        assertThatThrownBy(() -> offreService.consulterPourEtudiant(alice, id))
                .isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> candidatureService.candidater(dylan, id, "Motivé"))
                .isInstanceOf(CandidaturesClosesException.class);

        // le tuteur et le responsable voient toujours l'offre
        assertThat(offreService.listerPourTuteur(tuteur)).contains(expiree);
        assertThat(offreService.listerPourResponsable(responsable)).contains(expiree);
        assertThat(offreService.consulterPourResponsable(responsable, id)).isEqualTo(expiree);

        // la candidature déjà déposée suit son cycle normal
        Candidature candidature = donnees.candidature("etu.alice", OFFRE_EXPIREE);
        candidatureService.passerEnEtude(tuteur, candidature.getId());
        candidatureService.retenir(tuteur, candidature.getId());
        candidatureService.accepter(alice, candidature.getId());
        assertThat(candidature.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(expiree.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(candidatureService.mesCandidatures(alice)).contains(candidature);
    }

    @Test
    void uneOffreDontLaDateLimiteEstAujourdhuiResteOuverte() {
        Utilisateur tuteur = donnees.utilisateur("tuteur.nebula");
        Utilisateur responsable = donnees.utilisateur("resp.info");
        Utilisateur dylan = donnees.utilisateur("etu.dylan");
        Offre offre = offreService.creer(tuteur, new DonneesOffre("Stage du jour", "D",
                responsable.getFiliere().getId(), 4, "Lille", 1, offreService.aujourdhui()));
        offreService.soumettre(tuteur, offre.getId());
        offreService.publier(responsable, offre.getId());
        assertThat(offreService.rechercherPourEtudiant(dylan, "du jour", null)).containsExactly(offre);
        assertThat(candidatureService.candidater(dylan, offre.getId(), "L")).isNotNull();
    }

    @Test
    void cycleCompletDUneOffreJusquAPourvueAvecHistorique() {
        Utilisateur tuteur = donnees.utilisateur("tuteur.nebula");
        Utilisateur responsable = donnees.utilisateur("resp.info");
        Utilisateur dylan = donnees.utilisateur("etu.dylan");
        Utilisateur alice = donnees.utilisateur("etu.alice");
        Long filiere = responsable.getFiliere().getId();

        Offre offre = offreService.creer(tuteur,
                new DonneesOffre("Stage sécurité", "Audit", filiere, 8, "Lille", 1, dansUnMois()));
        offreService.soumettre(tuteur, offre.getId());
        offreService.refuser(responsable, offre.getId(), "Préciser le périmètre");
        offreService.modifier(tuteur, offre.getId(),
                new DonneesOffre("Stage sécurité", "Audit applicatif", filiere, 8, "Lille", 1, dansUnMois()));
        offreService.soumettre(tuteur, offre.getId());
        offreService.publier(responsable, offre.getId());

        Candidature cDylan = candidatureService.candidater(dylan, offre.getId(), "Motivé");
        Candidature cAlice = candidatureService.candidater(alice, offre.getId(), "Motivée");
        candidatureService.passerEnEtude(tuteur, cDylan.getId());
        candidatureService.retenir(tuteur, cDylan.getId());
        candidatureService.accepter(dylan, cDylan.getId());

        assertThat(offre.getStatut()).isEqualTo(StatutOffre.POURVUE);
        assertThat(cAlice.getStatut()).isEqualTo(StatutCandidature.REFUSEE);

        List<HistoriqueStatut> historiqueOffre = offreService.historique(offre);
        assertThat(historiqueOffre).extracting(HistoriqueStatut::getNouveauStatut)
                .containsExactly("BROUILLON", "SOUMISE", "BROUILLON", "SOUMISE", "PUBLIEE", "POURVUE");
        assertThat(historiqueOffre).extracting(HistoriqueStatut::getAncienStatut)
                .containsExactly(null, "BROUILLON", "SOUMISE", "BROUILLON", "SOUMISE", "PUBLIEE");
        assertThat(historiqueOffre.get(2).getAuteur()).isEqualTo(responsable);
        assertThat(historiqueOffre.get(2).getCommentaire()).isEqualTo("Préciser le périmètre");
        assertThat(historiqueOffre).allSatisfy(h -> assertThat(h.getDateChangement()).isNotNull());

        assertThat(candidatureService.historique(cDylan)).extracting(HistoriqueStatut::getNouveauStatut)
                .containsExactly("SOUMISE", "EN_ETUDE", "RETENUE", "ACCEPTEE");
        assertThat(candidatureService.historique(cAlice)).extracting(HistoriqueStatut::getNouveauStatut)
                .containsExactly("SOUMISE", "REFUSEE");
    }

    @Test
    void accepterRetireLesAutresCandidaturesActives() {
        Utilisateur bruno = donnees.utilisateur("etu.bruno");
        Candidature retenue = donnees.candidature("etu.bruno", OFFRE_JAVA);
        Candidature autre = candidatureService.candidater(bruno,
                donnees.offre("Analyste de données junior").getId(), "L");

        candidatureService.accepter(bruno, retenue.getId());

        assertThat(retenue.getStatut()).isEqualTo(StatutCandidature.ACCEPTEE);
        assertThat(autre.getStatut()).isEqualTo(StatutCandidature.RETIREE);
        Offre java = donnees.offre(OFFRE_JAVA);
        assertThat(java.getPostesAttribues()).isEqualTo(1);
        assertThat(java.getStatut()).isEqualTo(StatutOffre.PUBLIEE);
        assertThat(candidatureService.historique(autre)).last()
                .satisfies(h -> assertThat(h.getAuteur()).isEqualTo(bruno));
        Long autreOffre = donnees.offre("Analyste de données junior").getId();
        assertThatThrownBy(() -> candidatureService.candidater(bruno, autreOffre, "L"))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void auPlusCinqCandidaturesActivesParEtudiant() {
        Utilisateur tuteur = donnees.utilisateur("tuteur.nebula");
        Utilisateur responsable = donnees.utilisateur("resp.info");
        Utilisateur dylan = donnees.utilisateur("etu.dylan"); // une candidature refusée, donc inactive
        for (int i = 1; i <= 6; i++) {
            Offre o = offreService.creer(tuteur,
                    new DonneesOffre("Offre " + i, "D", responsable.getFiliere().getId(), 4, "Lyon", 1,
                            dansUnMois()));
            offreService.soumettre(tuteur, o.getId());
            offreService.publier(responsable, o.getId());
            Long id = o.getId();
            if (i <= 5) {
                candidatureService.candidater(dylan, id, "L" + i);
            } else {
                assertThatThrownBy(() -> candidatureService.candidater(dylan, id, "L6"))
                        .isInstanceOf(RegleMetierException.class).hasMessageContaining("5 candidatures actives");
            }
        }
    }

    @Test
    void tableauDeBordCalculeSurLesDonneesDeDemonstration() {
        TableauDeBord info = tableauDeBordService.calculer(donnees.utilisateur("resp.info"));
        assertThat(info.offresParStatut()).containsEntry(StatutOffre.PUBLIEE, 3L)
                .containsEntry(StatutOffre.POURVUE, 1L).containsEntry(StatutOffre.SOUMISE, 1L)
                .containsEntry(StatutOffre.BROUILLON, 1L);
        assertThat(info.totalCandidatures()).isEqualTo(7);
        assertThat(info.nombreEtudiants()).isEqualTo(4);
        assertThat(info.etudiantsPlaces()).isEqualTo(1);
        assertThat(info.tauxPlacement()).isEqualTo(25.0);

        TableauDeBord gea = tableauDeBordService.calculer(donnees.utilisateur("resp.gea"));
        assertThat(gea.totalOffres()).isEqualTo(3);
        assertThat(gea.totalCandidatures()).isEqualTo(1);
        assertThat(gea.tauxPlacement()).isZero();
    }

    @Test
    void rechercheIgnoreLaCasseEtLesJokers() {
        Utilisateur alice = donnees.utilisateur("etu.alice");
        assertThat(offreService.rechercherPourEtudiant(alice, "JAVA", "LYON")).extracting(Offre::getTitre)
                .containsExactly(OFFRE_JAVA);
        assertThat(offreService.rechercherPourEtudiant(alice, "%", null)).hasSize(2);
        assertThat(offreService.rechercherPourEtudiant(alice, "comptable", null)).isEmpty();
    }
}
