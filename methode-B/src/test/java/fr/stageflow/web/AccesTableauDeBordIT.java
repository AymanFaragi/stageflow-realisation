package fr.stageflow.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AccesTableauDeBordIT extends SocleTableauDeBord {

    @ParameterizedTest
    @ValueSource(strings = {"lina.morel", "paul.garnier", "yves.marchand"})
    @DisplayName("CA-08.3 – T-08.6 : Lina, Paul et Yves n'ont pas accès au tableau de bord d'Informatique")
    void interditInformatique(String identifiant) throws Exception {
        lire(tableauDeBord(donnees.idInformatique()), connecter(identifiant)).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CA-08.3 – T-08.6 : Claire n'a pas accès au tableau de bord de Gestion")
    void interditUneAutreFiliere() throws Exception {
        lire(tableauDeBord(donnees.idGestion()), connecter("claire.fontaine")).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("CA-08.3 – T-08.6 : un visiteur anonyme est envoyé à la page de connexion")
    void renvoieLAnonyme() throws Exception {
        mvc.perform(get(tableauDeBord(donnees.idInformatique()))).andExpect(redirectedUrlPattern("**/connexion"));
    }

    @Test
    @DisplayName("CA-08.3 – T-08.6 : une filière inexistante donne 404 à un responsable, 403 à un étudiant (D-15)")
    void filiereInexistante() throws Exception {
        lire(tableauDeBord(INEXISTANTE), connecter("claire.fontaine")).andExpect(status().isNotFound());
        lire(tableauDeBord(INEXISTANTE), connecter("lina.morel")).andExpect(status().isForbidden());
    }
}
