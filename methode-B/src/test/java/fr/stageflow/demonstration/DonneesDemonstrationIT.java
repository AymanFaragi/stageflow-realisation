package fr.stageflow.demonstration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DonneesDemonstrationIT {

    private static final String MOT_DE_PASSE = UUID.randomUUID().toString();

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void fixerLeMotDePasse(DynamicPropertyRegistry proprietes) {
        proprietes.add("STAGEFLOW_DEMO_PASSWORD", () -> MOT_DE_PASSE);
    }

    @Test
    @DisplayName("CA-01.1 – T-01.15 : les comptes sont ceux de donnees.md § 6")
    void creeLesComptes() {
        assertThat(lignes("""
                SELECT u.identifiant || '|' || u.prenom || ' ' || u.nom || '|' || u.role || '|'
                       || COALESCE(f.nom, e.nom)
                FROM utilisateur u LEFT JOIN filiere f ON f.id = u.filiere_id
                     LEFT JOIN entreprise e ON e.id = u.entreprise_id""")).containsExactlyInAnyOrder(
                "lina.morel|Lina Morel|ETUDIANT|Informatique",
                "hugo.bernard|Hugo Bernard|ETUDIANT|Informatique",
                "ines.caron|Inès Caron|ETUDIANT|Informatique",
                "noe.lambert|Noé Lambert|ETUDIANT|Informatique",
                "sacha.petit|Sacha Petit|ETUDIANT|Gestion",
                "paul.garnier|Paul Garnier|TUTEUR|Novatek",
                "nadia.leroux|Nadia Leroux|TUTEUR|Novatek",
                "marc.dubreuil|Marc Dubreuil|TUTEUR|Alizé Conseil",
                "claire.fontaine|Claire Fontaine|RESPONSABLE|Informatique",
                "yves.marchand|Yves Marchand|RESPONSABLE|Gestion");
    }

    @Test
    @DisplayName("CA-01.1 – T-01.15 : les offres sont celles de donnees.md § 6")
    void creeLesOffres() {
        assertThat(lignes("""
                SELECT o.titre || '|' || e.nom || '|' || f.nom || '|' || o.lieu || '|' || o.duree_semaines || '|'
                       || o.nombre_postes || '|' || o.statut
                FROM offre o JOIN filiere f ON f.id = o.filiere_id
                     JOIN entreprise e ON e.id = o.entreprise_id""")).containsExactlyInAnyOrder(
                "Développeur web|Novatek|Informatique|Tours|12|2|PUBLIEE",
                "Testeur logiciel|Novatek|Informatique|Orléans|10|1|PUBLIEE",
                "Administrateur réseau|Alizé Conseil|Informatique|Blois|16|1|PUBLIEE",
                "Analyste de données|Alizé Conseil|Informatique|Orléans|24|3|PUBLIEE",
                "Intégrateur web|Novatek|Informatique|Bourges|8|1|PUBLIEE",
                "Support technique|Novatek|Informatique|Orléans|12|1|POURVUE",
                "Développeur mobile|Alizé Conseil|Informatique|Tours|20|2|SOUMISE",
                "Architecte cloud|Novatek|Informatique|Orléans|24|1|BROUILLON",
                "Assistanat comptable|Alizé Conseil|Gestion|Blois|8|1|PUBLIEE",
                "Contrôle de gestion|Novatek|Gestion|Tours|16|1|SOUMISE");
        assertThat(lignes("SELECT titre FROM offre WHERE LOWER(description) LIKE '%java%'")).isEmpty();
    }

    @Test
    @DisplayName("CA-01.1 – T-01.15 : les mots de passe sont hachés et chaque compte peut se connecter")
    void connecteChaqueCompte() throws Exception {
        assertThat(lignes("SELECT mot_de_passe_hache FROM utilisateur"))
                .allSatisfy(hache -> assertThat(hache).startsWith("$2").doesNotContain(MOT_DE_PASSE));

        for (String identifiant : lignes("SELECT identifiant FROM utilisateur")) {
            mvc.perform(formLogin("/connexion").user("identifiant", identifiant)
                    .password("motDePasse", MOT_DE_PASSE)).andExpect(authenticated().withUsername(identifiant));
        }
    }

    @Test
    @DisplayName("CA-02.2, CA-06.2 – T-02.18, T-03.17, T-06.15 : chaque offre a son historique")
    void creeLHistorique() {
        assertThat(lignes("""
                SELECT o.titre || '|' || u.identifiant || '|' || COALESCE(c.ancien_statut, 'aucun') || '|'
                       || c.nouveau_statut
                FROM changement_offre c JOIN offre o ON o.id = c.offre_id
                     JOIN utilisateur u ON u.id = c.auteur_id
                WHERE c.date_heure BETWEEN CURRENT_TIMESTAMP - INTERVAL '30' DAY AND CURRENT_TIMESTAMP
                ORDER BY o.id, c.date_heure""")).containsExactly(
                "Développeur web|paul.garnier|aucun|BROUILLON",
                "Développeur web|paul.garnier|BROUILLON|SOUMISE",
                "Développeur web|claire.fontaine|SOUMISE|PUBLIEE",
                "Testeur logiciel|nadia.leroux|aucun|BROUILLON",
                "Testeur logiciel|nadia.leroux|BROUILLON|SOUMISE",
                "Testeur logiciel|claire.fontaine|SOUMISE|PUBLIEE",
                "Administrateur réseau|marc.dubreuil|aucun|BROUILLON",
                "Administrateur réseau|marc.dubreuil|BROUILLON|SOUMISE",
                "Administrateur réseau|claire.fontaine|SOUMISE|PUBLIEE",
                "Analyste de données|marc.dubreuil|aucun|BROUILLON",
                "Analyste de données|marc.dubreuil|BROUILLON|SOUMISE",
                "Analyste de données|claire.fontaine|SOUMISE|PUBLIEE",
                "Intégrateur web|paul.garnier|aucun|BROUILLON",
                "Intégrateur web|paul.garnier|BROUILLON|SOUMISE",
                "Intégrateur web|claire.fontaine|SOUMISE|PUBLIEE",
                "Support technique|paul.garnier|aucun|BROUILLON",
                "Support technique|paul.garnier|BROUILLON|SOUMISE",
                "Support technique|claire.fontaine|SOUMISE|PUBLIEE",
                "Support technique|noe.lambert|PUBLIEE|POURVUE",
                "Développeur mobile|marc.dubreuil|aucun|BROUILLON",
                "Développeur mobile|marc.dubreuil|BROUILLON|SOUMISE",
                "Architecte cloud|paul.garnier|aucun|BROUILLON",
                "Architecte cloud|paul.garnier|BROUILLON|SOUMISE",
                "Architecte cloud|claire.fontaine|SOUMISE|BROUILLON",
                "Assistanat comptable|marc.dubreuil|aucun|BROUILLON",
                "Assistanat comptable|marc.dubreuil|BROUILLON|SOUMISE",
                "Assistanat comptable|yves.marchand|SOUMISE|PUBLIEE",
                "Contrôle de gestion|nadia.leroux|aucun|BROUILLON",
                "Contrôle de gestion|nadia.leroux|BROUILLON|SOUMISE");
    }

    @Test
    @DisplayName("CA-03.2 – T-03.17 : le seul motif de refus est celui de donnees.md § 6")
    void creeLeMotifDeRefus() {
        assertThat(lignes("""
                SELECT o.titre || '|' || c.motif FROM changement_offre c JOIN offre o ON o.id = c.offre_id
                WHERE c.motif IS NOT NULL""")).containsExactly("Architecte cloud|Préciser les missions confiées");
    }

    @Test
    @DisplayName("CA-04.1, CA-05.1, CA-06.1, CA-07.1 – T-04.18, T-06.15, T-07.9 : les candidatures, hors O6, ont "
            + "leur historique")
    void creeLesCandidatures() {
        assertThat(lignes("""
                SELECT u.identifiant || '|' || o.titre || '|' || c.statut || '|' || a.identifiant || '|'
                       || COALESCE(h.ancien_statut, 'aucun') || '|' || h.nouveau_statut
                FROM candidature c JOIN utilisateur u ON u.id = c.etudiant_id JOIN offre o ON o.id = c.offre_id
                     JOIN changement_candidature h ON h.candidature_id = c.id
                     JOIN utilisateur a ON a.id = h.auteur_id
                WHERE h.date_heure BETWEEN CURRENT_TIMESTAMP - INTERVAL '30' DAY AND CURRENT_TIMESTAMP
                      AND h.date_heure > (SELECT MAX(p.date_heure) FROM changement_offre p
                                          WHERE p.offre_id = o.id)""")).containsExactlyInAnyOrder(
                "ines.caron|Développeur web|RETENUE|ines.caron|aucun|SOUMISE",
                "ines.caron|Développeur web|RETENUE|nadia.leroux|SOUMISE|EN_ETUDE",
                "ines.caron|Développeur web|RETENUE|nadia.leroux|EN_ETUDE|RETENUE",
                "ines.caron|Testeur logiciel|SOUMISE|ines.caron|aucun|SOUMISE",
                "ines.caron|Administrateur réseau|EN_ETUDE|ines.caron|aucun|SOUMISE",
                "ines.caron|Administrateur réseau|EN_ETUDE|marc.dubreuil|SOUMISE|EN_ETUDE",
                "ines.caron|Analyste de données|SOUMISE|ines.caron|aucun|SOUMISE",
                "ines.caron|Intégrateur web|EN_ETUDE|ines.caron|aucun|SOUMISE",
                "ines.caron|Intégrateur web|EN_ETUDE|paul.garnier|SOUMISE|EN_ETUDE",
                "hugo.bernard|Analyste de données|RETIREE|hugo.bernard|aucun|SOUMISE",
                "hugo.bernard|Analyste de données|RETIREE|hugo.bernard|SOUMISE|RETIREE",
                "hugo.bernard|Intégrateur web|REFUSEE|hugo.bernard|aucun|SOUMISE",
                "hugo.bernard|Intégrateur web|REFUSEE|paul.garnier|SOUMISE|EN_ETUDE",
                "hugo.bernard|Intégrateur web|REFUSEE|paul.garnier|EN_ETUDE|REFUSEE",
                "noe.lambert|Développeur web|RETIREE|noe.lambert|aucun|SOUMISE",
                "noe.lambert|Développeur web|RETIREE|noe.lambert|SOUMISE|RETIREE",
                "sacha.petit|Assistanat comptable|SOUMISE|sacha.petit|aucun|SOUMISE");
        assertThat(lignes("SELECT id FROM candidature")).hasSize(11);
    }

    @Test
    @DisplayName("CA-05.1, CA-06.1, CA-07.1 – T-05.14, T-06.15, T-07.9 : le dernier changement de chaque candidature "
            + "est celui de donnees.md § 6")
    void faitAvancerLesCandidatures() {
        assertThat(lignes("""
                SELECT u.identifiant || '|' || o.titre || '|' || c.statut || '|' || a.identifiant
                FROM candidature c JOIN utilisateur u ON u.id = c.etudiant_id JOIN offre o ON o.id = c.offre_id
                     JOIN changement_candidature h ON h.candidature_id = c.id
                     JOIN utilisateur a ON a.id = h.auteur_id
                WHERE h.id = (SELECT MAX(d.id) FROM changement_candidature d WHERE d.candidature_id = c.id)
                      AND h.nouveau_statut = c.statut""")).containsExactlyInAnyOrder(
                "ines.caron|Développeur web|RETENUE|nadia.leroux",
                "ines.caron|Testeur logiciel|SOUMISE|ines.caron",
                "ines.caron|Administrateur réseau|EN_ETUDE|marc.dubreuil",
                "ines.caron|Analyste de données|SOUMISE|ines.caron",
                "ines.caron|Intégrateur web|EN_ETUDE|paul.garnier",
                "hugo.bernard|Analyste de données|RETIREE|hugo.bernard",
                "hugo.bernard|Intégrateur web|REFUSEE|paul.garnier",
                "hugo.bernard|Support technique|REFUSEE|noe.lambert",
                "noe.lambert|Développeur web|RETIREE|noe.lambert",
                "noe.lambert|Support technique|ACCEPTEE|noe.lambert",
                "sacha.petit|Assistanat comptable|SOUMISE|sacha.petit");
        assertThat(lignes("""
                SELECT h.id FROM changement_candidature h JOIN changement_candidature p
                     ON p.candidature_id = h.candidature_id AND p.id < h.id
                WHERE p.date_heure >= h.date_heure""")).as("dates croissantes dans chaque historique").isEmpty();
    }

    @Test
    @DisplayName("CA-06.2 – T-06.15 : l'acceptation de Noé pourvoit O6 et ses seuls effets sont automatiques (I-09)")
    void pourvoitLOffreDeNoe() {
        assertThat(lignes("""
                SELECT u.identifiant || '|' || o.titre || '|' || h.nouveau_statut || '|' || a.identifiant
                FROM changement_candidature h JOIN candidature c ON c.id = h.candidature_id
                     JOIN utilisateur u ON u.id = c.etudiant_id JOIN offre o ON o.id = c.offre_id
                     JOIN utilisateur a ON a.id = h.auteur_id
                WHERE h.automatique""")).containsExactlyInAnyOrder(
                "hugo.bernard|Support technique|REFUSEE|noe.lambert",
                "noe.lambert|Développeur web|RETIREE|noe.lambert");
        assertThat(lignes("""
                SELECT o.titre || '|' || h.nouveau_statut FROM changement_offre h JOIN offre o ON o.id = h.offre_id
                WHERE h.automatique""")).containsExactly("Support technique|POURVUE");
        assertThat(lignes("""
                SELECT o.titre FROM offre o
                WHERE (o.statut = 'POURVUE') <> (o.nombre_postes = (SELECT COUNT(*) FROM candidature c
                                                   WHERE c.offre_id = o.id AND c.statut = 'ACCEPTEE'))
                   OR (o.statut = 'POURVUE' AND EXISTS (SELECT 1 FROM candidature c WHERE c.offre_id = o.id
                                                   AND c.statut IN ('SOUMISE', 'EN_ETUDE', 'RETENUE')))"""))
                .as("I-09").isEmpty();
    }

    @Test
    @DisplayName("CA-07.1 – T-07.9 : Hugo a retiré lui-même sa candidature à O4, sans mention automatique")
    void retireLaCandidatureDeHugo() {
        assertThat(lignes("""
                SELECT a.identifiant || '|' || h.ancien_statut || '|' || h.nouveau_statut || '|' || h.automatique
                FROM changement_candidature h JOIN candidature c ON c.id = h.candidature_id
                     JOIN utilisateur u ON u.id = c.etudiant_id JOIN offre o ON o.id = c.offre_id
                     JOIN utilisateur a ON a.id = h.auteur_id
                WHERE u.identifiant = 'hugo.bernard' AND o.titre = 'Analyste de données'
                      AND h.nouveau_statut = 'RETIREE'""")).containsExactly("hugo.bernard|SOUMISE|RETIREE|FALSE");
    }

    @Test
    @DisplayName("CA-08.1 – T-08.7 : Claire et Yves lisent les tableaux de bord de donnees.md § 6")
    void donneLesTableauxDeBordAttendus() throws Exception {
        assertThat(tableauDeBord("claire.fontaine", "Informatique")).contains(
                indicateur("Offres en brouillon", "1"), indicateur("Offres soumises", "1"),
                indicateur("Offres publiées", "5"), indicateur("Offres pourvues", "1"),
                indicateur("Candidatures", "10"), "<span>25,0\u00a0%</span> (1 étudiant placé sur 4)");
        assertThat(tableauDeBord("yves.marchand", "Gestion")).contains(
                indicateur("Offres en brouillon", "0"), indicateur("Offres soumises", "1"),
                indicateur("Offres publiées", "1"), indicateur("Offres pourvues", "0"),
                indicateur("Candidatures", "1"), "<span>0,0\u00a0%</span> (0 étudiant placé sur 1)");
    }

    /** La page du tableau de bord de la filière, lue par son responsable, sans les blancs entre les balises. */
    private String tableauDeBord(String identifiant, String filiere) throws Exception {
        MockHttpSession session = (MockHttpSession) mvc.perform(formLogin("/connexion")
                .user("identifiant", identifiant).password("motDePasse", MOT_DE_PASSE))
                .andReturn().getRequest().getSession(false);
        Long id = jdbc.queryForObject("SELECT id FROM filiere WHERE nom = ?", Long.class, filiere);
        return mvc.perform(get("/filieres/" + id + "/tableau-de-bord").session(session)).andReturn().getResponse()
                .getContentAsString().replaceAll(">\\s+<", "><");
    }

    private static String indicateur(String libelle, String valeur) {
        return "<th scope=\"row\">" + libelle + "</th><td>" + valeur + "</td>";
    }

    private List<String> lignes(String sql) {
        return jdbc.queryForList(sql, String.class);
    }
}
