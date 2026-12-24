package fr.stageflow.demonstration;

import static org.assertj.core.api.Assertions.assertThat;

import fr.stageflow.StageFlowApplication;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.UtilisateurRepository;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(OutputCaptureExtension.class)
class MotDePasseDemonstrationIT {

    private static final Pattern AFFICHAGE = Pattern.compile("Mot de passe de démonstration : (\\S+)");

    @Test
    @DisplayName("CA-01.1 – T-01.14 : deux démarrages donnent deux mots de passe, affichés et valables")
    void changeAChaqueDemarrage(CapturedOutput console) {
        String premierHache = demarrer("");
        String secondHache = demarrer("");

        List<String> affiches = AFFICHAGE.matcher(console.getOut()).results().map(r -> r.group(1)).toList();
        assertThat(affiches).hasSize(2).doesNotHaveDuplicates();
        assertThat(correspond(affiches.get(0), premierHache)).isTrue();
        assertThat(correspond(affiches.get(1), secondHache)).isTrue();
        assertThat(console.getOut()).contains("lina.morel", "paul.garnier", "claire.fontaine");
    }

    @Test
    @DisplayName("CA-01.1 – T-01.14 : STAGEFLOW_DEMO_PASSWORD fixe le mot de passe, sans l'afficher")
    void estFixeParLaVariable(CapturedOutput console) {
        String choisi = UUID.randomUUID().toString();

        assertThat(correspond(choisi, demarrer(choisi))).isTrue();
        assertThat(console.getOut()).contains("STAGEFLOW_DEMO_PASSWORD", "lina.morel").doesNotContain(choisi);
    }

    /** Démarre puis arrête l'application, et renvoie le mot de passe haché de Lina. */
    private static String demarrer(String variable) {
        try (ConfigurableApplicationContext application = new SpringApplicationBuilder(StageFlowApplication.class)
                .run("--server.port=0", "--STAGEFLOW_DEMO_PASSWORD=" + variable)) {
            return application.getBean(UtilisateurRepository.class).findByIdentifiant("lina.morel")
                    .map(Utilisateur::getMotDePasseHache).orElseThrow();
        }
    }

    private static boolean correspond(String motDePasse, String hache) {
        return new BCryptPasswordEncoder().matches(motDePasse, hache);
    }
}
