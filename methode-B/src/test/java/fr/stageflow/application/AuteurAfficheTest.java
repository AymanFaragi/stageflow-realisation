package fr.stageflow.application;

import static org.assertj.core.api.Assertions.assertThat;

import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.Utilisateur;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class AuteurAfficheTest {

    private final Filiere informatique = new Filiere("Informatique");
    private final Utilisateur lina = avecId(
            new Utilisateur("lina.morel", "Lina", "Morel", "hache", Role.ETUDIANT, informatique, null), 20L);
    private final Utilisateur paul = avecId(new Utilisateur("paul.garnier", "Paul", "Garnier", "hache", Role.TUTEUR,
            null, new Entreprise("Novatek")), 30L);

    @Test
    @DisplayName("CA-06.2 – T-06.8 : le tuteur lit le nom de l'étudiant, avec « (automatique) » s'il y a lieu")
    void tuteur() {
        assertThat(AuteurAffiche.nom(lina, true, Role.TUTEUR, 30L)).isEqualTo("Lina Morel (automatique)");
        assertThat(AuteurAffiche.nom(lina, false, Role.TUTEUR, 30L)).isEqualTo("Lina Morel");
    }

    @Test
    @DisplayName("CA-06.2 – T-06.8 : le responsable lit « un étudiant » (D-24), mais le nom d'un tuteur")
    void responsable() {
        assertThat(AuteurAffiche.nom(lina, true, Role.RESPONSABLE, 40L)).isEqualTo("un étudiant (automatique)");
        assertThat(AuteurAffiche.nom(paul, false, Role.RESPONSABLE, 40L)).isEqualTo("Paul Garnier");
    }

    @Test
    @DisplayName("CA-06.2 – T-06.8 : un étudiant lit son propre nom, jamais celui d'un autre étudiant (D-14)")
    void etudiant() {
        assertThat(AuteurAffiche.nom(lina, true, Role.ETUDIANT, 20L)).isEqualTo("Lina Morel (automatique)");
        assertThat(AuteurAffiche.nom(lina, true, Role.ETUDIANT, 21L)).isEqualTo("un étudiant (automatique)");
        assertThat(AuteurAffiche.nom(lina, false, Role.ETUDIANT, 21L)).isEqualTo("un étudiant");
        assertThat(AuteurAffiche.nom(paul, false, Role.ETUDIANT, 21L)).isEqualTo("Paul Garnier");
    }

    private static <T> T avecId(T entite, Long id) {
        ReflectionTestUtils.setField(entite, "id", id);
        return entite;
    }
}
