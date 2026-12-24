package fr.stageflow.web;

import static fr.stageflow.domaine.StatutOffre.BROUILLON;
import static fr.stageflow.domaine.StatutOffre.POURVUE;
import static fr.stageflow.domaine.StatutOffre.PUBLIEE;
import static fr.stageflow.domaine.StatutOffre.SOUMISE;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.SocleIntegration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RechercheOffreIT extends SocleIntegration {

    @Test
    @DisplayName("CA-01.1 – T-01.6 : Lina voit les offres publiées de sa filière, par titre, et aucune autre")
    void listeLesOffresOuvertes() throws Exception {
        donnees.offreInformatique("Testeur logiciel", "Recette", "Orléans", PUBLIEE);
        donnees.offreInformatique("Électronicien", "Cartes", "Blois", PUBLIEE);
        donnees.offreInformatique("Développeur web", "Pages", "Tours", PUBLIEE);
        donnees.offreInformatique("Architecte cloud", "Plans", "Orléans", BROUILLON);
        donnees.offreInformatique("Développeur mobile", "Applications", "Tours", SOUMISE);
        donnees.offreInformatique("Support technique", "Aide", "Orléans", POURVUE);
        donnees.offreGestion("Assistanat comptable", PUBLIEE);

        mvc.perform(get("/").session(connecter("lina.morel"))).andExpect(redirectedUrl("/offres"));
        mvc.perform(get("/offres").session(connecter("lina.morel")))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        stringContainsInOrder("Développeur web", "Électronicien", "Testeur logiciel")))
                .andExpect(content().string(not(containsString("Architecte cloud"))))
                .andExpect(content().string(not(containsString("Développeur mobile"))))
                .andExpect(content().string(not(containsString("Support technique"))))
                .andExpect(content().string(not(containsString("Assistanat comptable"))));
    }

    @Test
    @DisplayName("CA-01.1 – T-01.6 : Lina lit le détail d'une offre publiée, texte saisi échappé")
    void afficheLeDetail() throws Exception {
        Long id = donnees.offreInformatique("Testeur logiciel", "Écrire <script>des tests", "Orléans", PUBLIEE);

        mvc.perform(get("/offres/{id}", id).session(connecter("lina.morel")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Testeur logiciel")))
                .andExpect(content().string(containsString("Écrire &lt;script&gt;des tests")))
                .andExpect(content().string(containsString("Novatek")));
    }

    @Test
    @DisplayName("CA-01.2 – T-01.7 : la recherche par HTTP cumule les critères et conserve la saisie")
    void cherche() throws Exception {
        donnees.offreInformatique("Développeur Java", "Projet", "Orléans", PUBLIEE);
        donnees.offreInformatique("Développeur web", "Pages", "Tours", PUBLIEE);
        donnees.offreInformatique("Testeur logiciel", "Recette", "Orléans", PUBLIEE);

        mvc.perform(get("/offres").param("motCle", "DEVELOPPEUR").param("lieu", "orle")
                        .session(connecter("lina.morel")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Développeur Java")))
                .andExpect(content().string(not(containsString("Développeur web"))))
                .andExpect(content().string(not(containsString("Testeur logiciel"))))
                .andExpect(content().string(containsString("value=\"DEVELOPPEUR\"")))
                .andExpect(content().string(containsString("value=\"orle\"")));
    }

    @Test
    @DisplayName("CA-01.2 – T-01.7 : une recherche sans résultat donne un message et conserve la saisie")
    void chercheSansResultat() throws Exception {
        donnees.offreInformatique("Développeur Java", "Projet", "Orléans", PUBLIEE);

        mvc.perform(get("/offres").param("motCle", "boulanger").session(connecter("lina.morel")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucune offre ne correspond")))
                .andExpect(content().string(containsString("value=\"boulanger\"")));
    }
}
