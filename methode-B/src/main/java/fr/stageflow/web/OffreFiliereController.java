package fr.stageflow.web;

import fr.stageflow.application.OffreFiliereService;
import fr.stageflow.application.UtilisateurConnecte;
import fr.stageflow.domaine.RegleNonRespecteeException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages du responsable : les offres de sa filière, à publier ou à refuser. */
@Controller
@RequestMapping("/filiere/offres")
public class OffreFiliereController {

    private static final String VUE_DETAIL = "filiere/detail";
    private static final String VERS_LISTE = "redirect:/filiere/offres";
    private static final String VERS_OFFRE = VERS_LISTE + "/{id}";
    private static final String OFFRE = "offre";
    private static final String CONFIRMATION = "confirmation";

    private final OffreFiliereService offres;

    public OffreFiliereController(OffreFiliereService offres) {
        this.offres = offres;
    }

    @GetMapping
    public String lister(@AuthenticationPrincipal UtilisateurConnecte responsable, Model modele) {
        modele.addAttribute("offres", offres.lister(responsable));
        return "filiere/liste";
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte responsable,
            Model modele) {
        modele.addAttribute(OFFRE, offres.consulter(id, responsable));
        modele.addAttribute(new RefusForm());
        return VUE_DETAIL;
    }

    @PostMapping("/{id}/publier")
    public String publier(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte responsable,
            RedirectAttributes redirection) {
        offres.publier(id, responsable);
        redirection.addFlashAttribute(CONFIRMATION, "Offre publiée. Les étudiants de la filière la voient.");
        return VERS_OFFRE;
    }

    /** Après un refus, l'offre est un brouillon que le responsable ne peut plus lire : il revient à la liste. */
    @PostMapping("/{id}/refuser")
    public String refuser(@PathVariable Long id, @Valid @ModelAttribute RefusForm formulaire, BindingResult erreurs,
            @AuthenticationPrincipal UtilisateurConnecte responsable, Model modele, RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            // Les droits et le statut passent avant les erreurs de saisie.
            modele.addAttribute(OFFRE, offres.lirePourDecider(id, responsable));
            return VUE_DETAIL;
        }
        offres.refuser(id, formulaire.getMotif(), responsable);
        redirection.addFlashAttribute(CONFIRMATION, "Offre refusée. L’entreprise peut lire le motif et la corriger.");
        return VERS_LISTE;
    }

    /** L'offre est déjà publiée ou pourvue : le responsable peut encore la lire, il y revient avec l'explication. */
    @ExceptionHandler(RegleNonRespecteeException.class)
    public String expliquer(RegleNonRespecteeException refus, HttpServletRequest requete,
            RedirectAttributes redirection) {
        Map<?, ?> variables = (Map<?, ?>) requete.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        redirection.addAttribute("id", variables.get("id"));
        redirection.addFlashAttribute("erreur", refus.getMessage());
        return VERS_OFFRE;
    }
}
