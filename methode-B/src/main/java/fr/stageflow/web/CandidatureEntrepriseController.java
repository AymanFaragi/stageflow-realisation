package fr.stageflow.web;

import fr.stageflow.application.CandidatureEntrepriseService;
import fr.stageflow.application.UtilisateurConnecte;
import fr.stageflow.domaine.RegleNonRespecteeException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages du tuteur : les candidatures reçues par les offres de son entreprise. */
@Controller
@RequestMapping("/entreprise/candidatures/{id}")
public class CandidatureEntrepriseController {

    private static final String VERS_CANDIDATURE = "redirect:/entreprise/candidatures/{id}";

    private final CandidatureEntrepriseService candidatures;

    public CandidatureEntrepriseController(CandidatureEntrepriseService candidatures) {
        this.candidatures = candidatures;
    }

    @GetMapping
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte tuteur,
            Model modele) {
        modele.addAttribute("candidature", candidatures.consulter(id, tuteur));
        return "entreprise/candidature";
    }

    @PostMapping("/etudier")
    public String mettreEnEtude(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte tuteur,
            RedirectAttributes redirection) {
        candidatures.mettreEnEtude(id, tuteur);
        return confirmer("Candidature mise en étude.", redirection);
    }

    @PostMapping("/retenir")
    public String retenir(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte tuteur,
            RedirectAttributes redirection) {
        candidatures.retenir(id, tuteur);
        return confirmer("Candidature retenue.", redirection);
    }

    @PostMapping("/refuser")
    public String refuser(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte tuteur,
            RedirectAttributes redirection) {
        candidatures.refuser(id, tuteur);
        return confirmer("Candidature refusée.", redirection);
    }

    /** La candidature reste lisible par le tuteur : il y revient avec l'explication. */
    @ExceptionHandler(RegleNonRespecteeException.class)
    public String expliquer(RegleNonRespecteeException refus, HttpServletRequest requete,
            RedirectAttributes redirection) {
        Map<?, ?> variables = (Map<?, ?>) requete.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        redirection.addAttribute("id", variables.get("id"));
        redirection.addFlashAttribute("erreur", refus.getMessage());
        return VERS_CANDIDATURE;
    }

    private static String confirmer(String message, RedirectAttributes redirection) {
        redirection.addFlashAttribute("confirmation", message);
        return VERS_CANDIDATURE;
    }
}
