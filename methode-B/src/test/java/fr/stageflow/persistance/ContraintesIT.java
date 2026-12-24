package fr.stageflow.persistance;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.stageflow.SocleIntegration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/** T-01.16 : la base refuse elle-même les données invalides (I-01, I-02, I-04). */
class ContraintesIT extends SocleIntegration {

    @Autowired
    private JdbcTemplate jdbc;

    @ParameterizedTest
    @CsvSource({"1,1", "52,1", "1,50", "52,50"})
    @DisplayName("I-04 – T-01.16 : durée et postes aux limites sont acceptés")
    void accepteLesLimites(int duree, int postes) {
        assertThatCode(() -> insererOffre("t", "d", "l", duree, postes)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"0,1", "53,1", "1,0", "1,51"})
    @DisplayName("I-04 – T-01.16 : durée et postes hors limites sont refusés")
    void refuseHorsLimites(int duree, int postes) {
        refuse(() -> insererOffre("t", "d", "l", duree, postes));
    }

    @Test
    @DisplayName("I-04 – T-01.16 : les longueurs maximales sont acceptées, un caractère de plus est refusé")
    void verifieLesLongueurs() {
        assertThatCode(() -> insererOffre("t".repeat(150), "d".repeat(5000), "l".repeat(100), 1, 1))
                .doesNotThrowAnyException();
        refuse(() -> insererOffre("t".repeat(151), "d", "l", 1, 1));
        refuse(() -> insererOffre("t", "d".repeat(5001), "l", 1, 1));
        refuse(() -> insererOffre("t", "d", "l".repeat(101), 1, 1));
        refuse(() -> insererOffre(null, "d", "l", 1, 1));
    }

    @Test
    @DisplayName("I-01 – T-01.16 : deux comptes ne peuvent pas avoir le même identifiant")
    void refuseLIdentifiantEnDouble() {
        refuse(() -> insererUtilisateur("lina.morel", "ETUDIANT", true, false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ETUDIANT", "RESPONSABLE", "TUTEUR"})
    @DisplayName("I-02 – T-01.16 : le rattachement doit correspondre au rôle")
    void verifieLeRattachement(String role) {
        boolean tuteur = "TUTEUR".equals(role);

        assertThatCode(() -> insererUtilisateur("correct", role, !tuteur, tuteur)).doesNotThrowAnyException();
        refuse(() -> insererUtilisateur("inverse", role, tuteur, !tuteur));
        refuse(() -> insererUtilisateur("double", role, true, true));
        refuse(() -> insererUtilisateur("aucun", role, false, false));
    }

    @ParameterizedTest
    @CsvSource({",BROUILLON,", "BROUILLON,SOUMISE,", "SOUMISE,BROUILLON,Motif", "SOUMISE,PUBLIEE,"})
    @DisplayName("RG-02, I-05 – T-02.18, T-03.17 : un changement de statut cohérent est accepté")
    void accepteUnChangement(String ancien, String nouveau, String motif) {
        insererOffre("t", "d", "l", 1, 1);

        assertThatCode(() -> insererChangement("paul.garnier", ancien, nouveau, motif))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"paul.garnier,,SOUMISE", "paul.garnier,SOUMISE,SOUMISE", "paul.garnier,BROUILLON,",
        "paul.garnier,BROUILLON,INCONNU", "inconnu,,BROUILLON"})
    @DisplayName("RG-02 – T-02.18 : un changement incohérent, sans statut ou sans auteur est refusé")
    void refuseUnChangement(String auteur, String ancien, String nouveau) {
        insererOffre("t", "d", "l", 1, 1);

        refuse(() -> insererChangement(auteur, ancien, nouveau, null));
    }

    @ParameterizedTest
    @CsvSource({"SOUMISE,BROUILLON,", ",BROUILLON,Motif", "BROUILLON,SOUMISE,Motif", "SOUMISE,PUBLIEE,Motif"})
    @DisplayName("I-05 – T-03.17 : un motif manquant pour un refus, ou présent ailleurs, est refusé")
    void verifieLaPresenceDuMotif(String ancien, String nouveau, String motif) {
        insererOffre("t", "d", "l", 1, 1);

        refuse(() -> insererChangement("claire.fontaine", ancien, nouveau, motif));
    }

    @Test
    @DisplayName("I-05 – T-03.17 : un motif contient 1 000 caractères au plus")
    void verifieLaLongueurDuMotif() {
        insererOffre("t", "d", "l", 1, 1);

        assertThatCode(() -> insererChangement("claire.fontaine", "SOUMISE", "BROUILLON", "m".repeat(1000)))
                .doesNotThrowAnyException();
        refuse(() -> insererChangement("claire.fontaine", "SOUMISE", "BROUILLON", "m".repeat(1001)));
    }

    @Test
    @DisplayName("I-03 – T-04.18 : un étudiant a une seule candidature par offre")
    void refuseUneSecondeCandidature() {
        insererOffre("t", "d", "l", 1, 1);
        insererCandidature("lina.morel", "Lettre", "RETIREE");

        refuse(() -> insererCandidature("lina.morel", "Autre lettre", "SOUMISE"));
        assertThatCode(() -> insererCandidature("hugo.bernard", "Lettre", "SOUMISE")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("I-04 – T-04.18 : lettre de 5 000 caractères au plus, lettre et statut obligatoires")
    void verifieLaCandidature() {
        insererOffre("t", "d", "l", 1, 1);

        refuse(() -> insererCandidature("lina.morel", "l".repeat(5001), "SOUMISE"));
        refuse(() -> insererCandidature("lina.morel", null, "SOUMISE"));
        refuse(() -> insererCandidature("lina.morel", "Lettre", null));
        refuse(() -> insererCandidature("lina.morel", "Lettre", "INCONNU"));
        refuse(() -> insererCandidature("inconnu", "Lettre", "SOUMISE"));
        assertThatCode(() -> insererCandidature("lina.morel", "l".repeat(5000), "SOUMISE"))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RG-02 – T-04.18 : l'historique d'une candidature commence par « soumise » et change de statut")
    void verifieLHistoriqueDUneCandidature() {
        insererOffre("t", "d", "l", 1, 1);
        insererCandidature("lina.morel", "Lettre", "SOUMISE");

        assertThatCode(() -> insererChangementDeCandidature("lina.morel", null, "SOUMISE"))
                .doesNotThrowAnyException();
        assertThatCode(() -> insererChangementDeCandidature("paul.garnier", "SOUMISE", "EN_ETUDE"))
                .doesNotThrowAnyException();
        refuse(() -> insererChangementDeCandidature("lina.morel", null, "EN_ETUDE"));
        refuse(() -> insererChangementDeCandidature("lina.morel", "SOUMISE", "SOUMISE"));
        refuse(() -> insererChangementDeCandidature("inconnu", null, "SOUMISE"));
    }

    private void insererCandidature(String etudiant, String lettre, String statut) {
        jdbc.update("""
                INSERT INTO candidature (etudiant_id, offre_id, lettre, statut)
                VALUES ((SELECT id FROM utilisateur WHERE identifiant = ?), (SELECT MIN(id) FROM offre), ?, ?)""",
                etudiant, lettre, statut);
    }

    private void insererChangementDeCandidature(String auteur, String ancien, String nouveau) {
        jdbc.update("""
                INSERT INTO changement_candidature (candidature_id, auteur_id, date_heure, ancien_statut,
                                                    nouveau_statut)
                VALUES ((SELECT MIN(id) FROM candidature), (SELECT id FROM utilisateur WHERE identifiant = ?),
                        CURRENT_TIMESTAMP, ?, ?)""", auteur, ancien, nouveau);
    }

    private void insererChangement(String auteur, String ancien, String nouveau, String motif) {
        jdbc.update("""
                INSERT INTO changement_offre (offre_id, auteur_id, date_heure, ancien_statut, nouveau_statut,
                                              motif)
                VALUES ((SELECT MIN(id) FROM offre), (SELECT id FROM utilisateur WHERE identifiant = ?),
                        CURRENT_TIMESTAMP, ?, ?, ?)""", auteur, ancien, nouveau, motif);
    }

    private static void refuse(Runnable insertion) {
        assertThatThrownBy(insertion::run).isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insererOffre(String titre, String description, String lieu, int duree, int postes) {
        jdbc.update("""
                INSERT INTO offre (titre, description, lieu, duree_semaines, nombre_postes, statut, filiere_id,
                                   entreprise_id, version)
                VALUES (?, ?, ?, ?, ?, 'BROUILLON', (SELECT MIN(id) FROM filiere),
                        (SELECT MIN(id) FROM entreprise), 0)""", titre, description, lieu, duree, postes);
    }

    private void insererUtilisateur(String identifiant, String role, boolean filiere, boolean entreprise) {
        Long idFiliere = filiere ? jdbc.queryForObject("SELECT MIN(id) FROM filiere", Long.class) : null;
        Long idEntreprise = entreprise ? jdbc.queryForObject("SELECT MIN(id) FROM entreprise", Long.class) : null;
        jdbc.update("""
                INSERT INTO utilisateur (identifiant, prenom, nom, mot_de_passe_hache, role, filiere_id,
                                         entreprise_id)
                VALUES (?, 'Prénom', 'Nom', 'hache', ?, ?, ?)""", identifiant, role, idFiliere, idEntreprise);
    }
}
