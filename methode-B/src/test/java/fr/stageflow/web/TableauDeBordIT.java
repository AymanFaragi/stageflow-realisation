package fr.stageflow.web;

import static fr.stageflow.domaine.StatutCandidature.ACCEPTEE;
import static fr.stageflow.domaine.StatutCandidature.EN_ETUDE;
import static fr.stageflow.domaine.StatutCandidature.REFUSEE;
import static fr.stageflow.domaine.StatutCandidature.RETENUE;
import static fr.stageflow.domaine.StatutCandidature.RETIREE;
import static fr.stageflow.domaine.StatutCandidature.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import fr.stageflow.domaine.StatutOffre;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

class TableauDeBordIT extends SocleTableauDeBord {

    private static final String DESCRIPTION = "Missions";
    private static final String LIEU = "Tours";

    @Test
    @DisplayName("CA-08.1 – T-08.4 : Claire lit les indicateurs d'Informatique, sans aucune donnée de Gestion")
    void litLesIndicateursDeSaFiliere() throws Exception {
        jdbc.update("DELETE FROM utilisateur WHERE identifiant = 'noe.lambert'");
        donnees.sachaEnGestion();
        offre("Brouillon A", StatutOffre.BROUILLON);
        offre("Brouillon B", StatutOffre.BROUILLON);
        offre("Soumise", StatutOffre.SOUMISE);
        Long p1 = offre("Publiée 1", StatutOffre.PUBLIEE);
        Long p2 = offre("Publiée 2", StatutOffre.PUBLIEE);
        Long p3 = offre("Publiée 3", StatutOffre.PUBLIEE);
        Long pourvue = offre("Pourvue", StatutOffre.POURVUE);
        donnees.candidature("lina.morel", p2, REFUSEE);
        donnees.candidature("lina.morel", p3, RETIREE);
        donnees.candidature("lina.morel", pourvue, ACCEPTEE);
        donnees.candidature("hugo.bernard", p1, EN_ETUDE);
        donnees.candidature("hugo.bernard", p2, RETENUE);
        donnees.candidature("hugo.bernard", pourvue, REFUSEE);
        donnees.candidature("ines.caron", p1, SOUMISE);
        donnees.candidature("ines.caron", p2, SOUMISE);
        donnees.candidature("ines.caron", p3, REFUSEE);
        donnees.offreGestion("Contrôle de gestion", StatutOffre.SOUMISE);
        donnees.candidature("sacha.petit", donnees.offreGestion("Assistanat comptable", StatutOffre.POURVUE),
                ACCEPTEE);
        MockHttpSession claire = connecter("claire.fontaine");

        String page = lireLeTableauDeBord(donnees.idInformatique(), claire);

        assertThat(page).contains("Tableau de bord – Informatique", indicateur("Offres en brouillon", "2"),
                indicateur("Offres soumises", "1"), indicateur("Offres publiées", "3"),
                indicateur("Offres pourvues", "1"), indicateur("Candidatures", "9"),
                taux("33,3 %", "1 étudiant placé sur 3"))
                .doesNotContain("Gestion", "Contrôle", "Assistanat", "Sacha");
        lire("/", claire).andExpect(content().string(containsString(
                "href=\"" + tableauDeBord(donnees.idInformatique()) + "\"")));
    }

    @Test
    @DisplayName("CA-08.2 – T-08.5 : Gestion, sans offre ni candidature mais avec un étudiant, affiche 0 et 0,0 %")
    void afficheZeroPourcent() throws Exception {
        donnees.sachaEnGestion();
        offre("Développeur Java", StatutOffre.PUBLIEE);

        String page = lireLeTableauDeBord(donnees.idGestion(), connecter("yves.marchand"));

        assertThat(page).contains(indicateur("Offres en brouillon", "0"), indicateur("Offres soumises", "0"),
                indicateur("Offres publiées", "0"), indicateur("Offres pourvues", "0"),
                indicateur("Candidatures", "0"), taux("0,0 %", "0 étudiant placé sur 1"));
    }

    @Test
    @DisplayName("CA-08.2 – T-08.5 : une filière sans étudiant affiche 0 partout et un taux « – »")
    void afficheUnTiret() throws Exception {
        Long mecanique = donnees.filiereSansEtudiant("Mécanique", "remi.vasseur");

        String page = lireLeTableauDeBord(mecanique, connecter("remi.vasseur"));

        assertThat(page).contains(indicateur("Offres en brouillon", "0"), indicateur("Offres soumises", "0"),
                indicateur("Offres publiées", "0"), indicateur("Offres pourvues", "0"),
                indicateur("Candidatures", "0"), taux("–", "0 étudiant placé sur 0"));
    }

    private Long offre(String titre, StatutOffre statut) {
        return donnees.offreInformatique(titre, DESCRIPTION, LIEU, statut);
    }
}
