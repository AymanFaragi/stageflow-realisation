package fr.stageflow.web;

import fr.stageflow.application.TableauDeBord;
import fr.stageflow.application.TableauDeBordService;
import fr.stageflow.application.UtilisateurConnecte;
import java.math.BigDecimal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Le tableau de bord d'une filière, lu par son responsable (EF-10). */
@Controller
public class TableauDeBordController {

    private final TableauDeBordService tableaux;

    public TableauDeBordController(TableauDeBordService tableaux) {
        this.tableaux = tableaux;
    }

    @GetMapping("/filieres/{id}/tableau-de-bord")
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte responsable,
            Model modele) {
        TableauDeBord tableau = tableaux.consulter(id, responsable);
        modele.addAttribute("tableau", tableau);
        modele.addAttribute("taux", enPourcentage(tableau.tauxDePlacement()));
        modele.addAttribute("placement", placement(tableau));
        return "filiere/tableau-de-bord";
    }

    /** « 33,3 % », avec une espace insécable, ou « – » sans étudiant (D-20). */
    static String enPourcentage(BigDecimal taux) {
        return taux == null ? "–" : taux.toPlainString().replace('.', ',') + "\u00a0%";
    }

    /** « 1 étudiant placé sur 4 », « 2 étudiants placés sur 4 ». */
    private static String placement(TableauDeBord tableau) {
        String etudiants = tableau.etudiantsPlaces() > 1 ? " étudiants placés sur " : " étudiant placé sur ";
        return tableau.etudiantsPlaces() + etudiants + tableau.etudiants();
    }
}
