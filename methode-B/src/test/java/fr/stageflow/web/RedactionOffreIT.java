package fr.stageflow.web;

import static fr.stageflow.domaine.StatutOffre.POURVUE;
import static fr.stageflow.domaine.StatutOffre.PUBLIEE;
import static fr.stageflow.domaine.StatutOffre.SOUMISE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.stageflow.domaine.StatutOffre;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.util.MultiValueMap;

class RedactionOffreIT extends SocleEntreprise {

    @Test
    @DisplayName("CA-02.1 – T-02.6 : l'offre de Paul est un brouillon de Novatek avec les valeurs saisies")
    void creeUneOffre() throws Exception {
        MockHttpSession paul = connecter("paul.garnier");
        lire(OFFRES + "/nouvelle", paul).andExpect(status().isOk());

        creer(saisie(), paul).andExpect(status().is3xxRedirection());

        Long id = verifierLaSeuleOffre("Développeur Java", "Participer à un projet", 12, "Orléans", 2);
        assertThat(nombreDeChangements(id)).isEqualTo(1);
        lire(page(id), paul).andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("Développeur Java", "Brouillon enregistré",
                        "Brouillon", "Informatique", "Orléans", "12 semaines", "Participer à un projet",
                        "Paul Garnier", "aucun", "Brouillon")));
    }

    @ParameterizedTest
    @CsvSource({"150,5000,52,100,50", "1,1,1,1,1"})
    @DisplayName("CA-02.1 – T-02.6 : les valeurs aux limites sont enregistrées")
    void creeAuxLimites(int titre, int description, int duree, int lieu, int postes) throws Exception {
        MultiValueMap<String, String> champs = saisie();
        champs.setAll(Map.of("titre", "t".repeat(titre), "description", "d".repeat(description),
                "dureeSemaines", "" + duree, "lieu", "l".repeat(lieu), "nombrePostes", "" + postes));

        creer(champs, connecter("paul.garnier")).andExpect(status().is3xxRedirection());

        verifierLaSeuleOffre("t".repeat(titre), "d".repeat(description), duree, "l".repeat(lieu), postes);
    }

    @Test
    @DisplayName("CA-02.1 – T-02.7 : Nadia modifie le brouillon de Paul")
    void modifieLeBrouillonDUnCollegue() throws Exception {
        Long id = donnees.brouillonDePaul("Développeur Java");
        MockHttpSession nadia = connecter("nadia.leroux");

        lire(page(id) + "/modifier", nadia).andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"Développeur Java\"")))
                .andExpect(content().string(containsString("Participer à un projet")))
                .andExpect(content().string(containsString("value=\"12\"")));
        modifier(id, saisie("dureeSemaines", "16"), version(id), nadia).andExpect(redirectedUrl(page(id)));

        verifierLaSeuleOffre("Développeur Java", "Participer à un projet", 16, "Orléans", 2);
        assertThat(nombreDeChangements(id)).isEqualTo(1);
    }

    @Test
    @DisplayName("CA-02.1 – T-02.8 : un retour à la ligne du navigateur compte pour un seul caractère")
    void compteUnRetourALaLignePourUnCaractere() throws Exception {
        MockHttpSession paul = connecter("paul.garnier");

        creer(saisie("description", "a\r\n".repeat(2500) + "b"), paul).andExpect(status().isOk());
        assertThat(nombreDOffres()).isZero();

        creer(saisie("description", "a\r\n".repeat(2500)), paul).andExpect(status().is3xxRedirection());
        verifierLaSeuleOffre("Développeur Java", "a\n".repeat(2500), 12, "Orléans", 2);
    }

    @Test
    @DisplayName("CA-02.2 – T-02.9 : la soumission de Nadia est historisée, à l'heure de Paris")
    void soumetUneOffre() throws Exception {
        Long id = donnees.brouillonDePaul("Développeur Java");
        MockHttpSession nadia = connecter("nadia.leroux");
        Instant avant = Instant.now();

        soumettre(id, nadia).andExpect(redirectedUrl(page(id)));

        assertThat(statut(id)).isEqualTo("SOUMISE");
        Map<String, Object> ligne = jdbc.queryForMap("""
                SELECT u.identifiant, c.date_heure, c.ancien_statut, c.nouveau_statut
                FROM changement_offre c JOIN utilisateur u ON u.id = c.auteur_id
                WHERE c.offre_id = ? ORDER BY c.id DESC LIMIT 1""", id);
        assertThat(ligne).containsEntry("identifiant", "nadia.leroux").containsEntry("ancien_statut", "BROUILLON")
                .containsEntry("nouveau_statut", "SOUMISE");
        assertThat(((OffsetDateTime) ligne.get("date_heure")).toInstant())
                .isBetween(avant.minusMillis(1), Instant.now().plusMillis(1));

        jdbc.update("""
                UPDATE changement_offre SET date_heure = TIMESTAMP WITH TIME ZONE '2026-07-01 22:30:00+00'
                WHERE nouveau_statut = 'SOUMISE'""");
        lire(page(id), nadia).andExpect(content().string(
                stringContainsInOrder("02/07/2026 00:30", "Nadia Leroux", "Brouillon", "Soumise")));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
        "titre, '', Saisissez un titre", "titre, '   ', Saisissez un titre", "titre, null, Saisissez un titre",
        "description, '', Saisissez une description", "filiereId, '', Choisissez une filière",
        "dureeSemaines, '', Saisissez une durée", "lieu, '', Saisissez un lieu",
        "nombrePostes, '', Saisissez un nombre de postes",
        "dureeSemaines, 0, entre 1 et 52", "dureeSemaines, 53, entre 1 et 52",
        "nombrePostes, 0, entre 1 et 50", "nombrePostes, 51, entre 1 et 50",
        "dureeSemaines, douze, nombre entier", "nombrePostes, 1.5, nombre entier",
        "filiereId, 999999, Choisissez une filière", "filiereId, abc, Choisissez une filière"})
    @DisplayName("CA-02.3 – T-02.10 : une valeur invalide donne un message sur son champ et garde la saisie")
    void refuseUneValeurInvalide(String champ, String valeur, String message) throws Exception {
        MultiValueMap<String, String> champs = saisie();
        if (valeur == null) {
            champs.remove(champ);
        } else {
            champs.set(champ, valeur);
        }

        creer(champs, connecter("paul.garnier")).andExpect(status().isOk())
                .andExpect(model().attributeErrorCount("offreForm", 1))
                .andExpect(model().attributeHasFieldErrors("offreForm", champ))
                .andExpect(content().string(stringContainsInOrder("id=\"" + champ + "-erreur\"", message)))
                .andExpect(content().string(containsString(
                        "titre".equals(champ) ? "Participer à un projet" : "value=\"Développeur Java\"")));

        assertThat(nombreDOffres()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"titre", "description", "lieu"})
    @DisplayName("CA-02.3 – T-02.10 : un texte fait d'espaces typographiques est vide")
    void refuseLesEspacesTypographiques(String champ) throws Exception {
        creer(saisie(champ, "\u2003\u2003"), connecter("paul.garnier")).andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("offreForm", champ));

        assertThat(nombreDOffres()).isZero();
    }

    @ParameterizedTest
    @CsvSource({"titre,151,150", "lieu,101,100", "description,5001,5000"})
    @DisplayName("CA-02.3 – T-02.10 : un texte trop long donne un message sur son champ, aussi en modification")
    void refuseUnTexteTropLong(String champ, int longueur, int maximum) throws Exception {
        Long id = donnees.brouillonDePaul("Développeur Java");
        MockHttpSession paul = connecter("paul.garnier");
        String avant = etatDesOffres();
        String texte = "x".repeat(longueur);

        creer(saisie(champ, texte), paul).andExpect(status().isOk())
                .andExpect(content().string(containsString(maximum + " caractères au plus")))
                .andExpect(content().string(containsString(texte)));
        modifier(id, saisie(champ, texte), version(id), paul).andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("offreForm", champ));

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @ParameterizedTest
    @EnumSource(value = StatutOffre.class, mode = EnumSource.Mode.EXCLUDE, names = "BROUILLON")
    @DisplayName("CA-02.3 – T-02.11 : une offre qui n'est plus en brouillon ne change pas, avec un message")
    void refuseHorsBrouillon(StatutOffre statut) throws Exception {
        Long id = donnees.offreInformatique("Testeur logiciel", "Recette", "Tours", statut);
        MockHttpSession paul = connecter("paul.garnier");
        String avant = etatDesOffres();

        lire(page(id) + "/modifier", paul).andExpect(redirectedUrl(page(id)));
        verifierLeMessage(id, paul);
        modifier(id, saisie(), version(id), paul).andExpect(redirectedUrl(page(id)));
        verifierLeMessage(id, paul);
        modifier(id, saisie("titre", ""), version(id), paul).andExpect(redirectedUrl(page(id)));
        verifierLeMessage(id, paul);
        soumettre(id, paul).andExpect(redirectedUrl(page(id)));
        verifierLeMessage(id, paul);

        assertThat(etatDesOffres()).isEqualTo(avant);
    }

    @Test
    @DisplayName("CA-02.1 – T-02.15 : la seconde modification d'un même brouillon est refusée (D-28)")
    void refuseUneVersionPerimee() throws Exception {
        Long id = donnees.brouillonDePaul("Développeur Java");
        long versionLue = version(id);
        MockHttpSession nadia = connecter("nadia.leroux");

        modifier(id, saisie("dureeSemaines", "16"), versionLue, connecter("paul.garnier"))
                .andExpect(redirectedUrl(page(id)));
        modifier(id, saisie("lieu", "Lieu de Nadia"), versionLue, nadia).andExpect(status().isOk())
                .andExpect(content().string(containsString("modifiée entre-temps")))
                .andExpect(content().string(containsString("href=\"" + page(id) + "/modifier\"")))
                .andExpect(content().string(containsString("value=\"Lieu de Nadia\"")));

        verifierLaSeuleOffre("Développeur Java", "Participer à un projet", 16, "Orléans", 2);
    }

    @Test
    @DisplayName("CA-02.1 – T-02.17 : le tuteur trouve toutes les offres de son entreprise, depuis l'accueil")
    void listeLesOffres() throws Exception {
        MockHttpSession nadia = connecter("nadia.leroux");
        lire("/", nadia).andExpect(content().string(containsString("href=\"" + OFFRES + "\"")));
        lire(OFFRES, nadia).andExpect(content().string(containsString("aucune offre")));

        donnees.offreInformatique("Testeur logiciel", "Recette", "Orléans", PUBLIEE);
        donnees.offreInformatique("Support technique", "Aide", "Orléans", POURVUE);
        donnees.offreInformatique("Électronicien", "Cartes", "Blois", SOUMISE);
        donnees.brouillonDePaul("Développeur Java");

        lire(OFFRES, nadia).andExpect(status().isOk()).andExpect(content().string(stringContainsInOrder(
                "Développeur Java", "Brouillon", "Électronicien", "Soumise", "Support technique", "Pourvue",
                "Testeur logiciel", "Publiée")));
    }

    @Test
    @DisplayName("CA-02.1 – T-02.17 : les actions ne sont proposées qu'en brouillon, et le texte est échappé")
    void proposeLesActionsUtiles() throws Exception {
        MockHttpSession paul = connecter("paul.garnier");
        Long brouillon = donnees.brouillonDePaul("<script>titre");
        Long soumise = donnees.offreInformatique("Testeur logiciel", "Recette", "Orléans", SOUMISE);

        lire(page(brouillon), paul).andExpect(status().isOk())
                .andExpect(content().string(containsString(page(brouillon) + "/modifier")))
                .andExpect(content().string(containsString(page(brouillon) + "/soumettre")))
                .andExpect(content().string(containsString("&lt;script&gt;titre")))
                .andExpect(content().string(not(containsString("<script>"))));
        lire(page(soumise), paul).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/modifier"))))
                .andExpect(content().string(not(containsString("/soumettre"))));
    }

    private void verifierLeMessage(Long id, MockHttpSession session) throws Exception {
        lire(page(id), session).andExpect(content().string(containsString("Seule une offre en brouillon")));
    }

    private Long verifierLaSeuleOffre(String titre, String description, int duree, String lieu, int postes) {
        Map<String, Object> offre = jdbc.queryForMap("""
                SELECT o.*, e.nom AS entreprise, f.nom AS filiere
                FROM offre o JOIN entreprise e ON e.id = o.entreprise_id JOIN filiere f ON f.id = o.filiere_id""");
        assertThat(offre).containsEntry("entreprise", "Novatek").containsEntry("filiere", "Informatique")
                .containsEntry("statut", "BROUILLON").containsEntry("titre", titre)
                .containsEntry("description", description).containsEntry("duree_semaines", duree)
                .containsEntry("lieu", lieu).containsEntry("nombre_postes", postes);
        return (Long) offre.get("id");
    }

    private String statut(Long id) {
        return jdbc.queryForObject("SELECT statut FROM offre WHERE id = ?", String.class, id);
    }

    private int nombreDOffres() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM offre", Integer.class);
    }
}
