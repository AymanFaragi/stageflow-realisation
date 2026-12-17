package fr.stageflow.web;

import fr.stageflow.application.CandidatureService;
import fr.stageflow.application.OffreService;
import fr.stageflow.application.UtilisateurConnecte;
import fr.stageflow.domaine.RegleNonRespecteeException;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages de l'étudiant : envoyer une candidature et suivre les siennes. */
@Controller
public class CandidatureController {

    private final CandidatureService candidatures;
    private final OffreService offres;

    public CandidatureController(CandidatureService candidatures, OffreService offres) {
        this.candidatures = candidatures;
        this.offres = offres;
    }

    @GetMapping("/candidatures")
    public String lister(@AuthenticationPrincipal UtilisateurConnecte etudiant, Model modele) {
        modele.addAttribute("candidatures", candidatures.lister(etudiant));
        return "candidatures/liste";
    }

    @GetMapping("/candidatures/{id}")
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte etudiant,
            Model modele) {
        modele.addAttribute("candidature", candidatures.consulter(id, etudiant));
        return "candidatures/detail";
    }

    @PostMapping("/offres/{id}/candidater")
    public String envoyer(@PathVariable Long id, @Valid @ModelAttribute CandidatureForm formulaire,
            BindingResult erreurs, @AuthenticationPrincipal UtilisateurConnecte etudiant, Model modele,
            RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            // Les droits et les règles passent avant les erreurs de saisie.
            candidatures.verifierEnvoiPossible(id, etudiant);
            modele.addAttribute("offre", offres.consulter(id, etudiant));
            modele.addAttribute("situation", candidatures.situer(id, etudiant));
            return "offres/detail";
        }
        redirection.addAttribute("candidature", candidatures.envoyer(id, formulaire.getLettre(), etudiant));
        redirection.addFlashAttribute("confirmation", "Candidature envoyée.");
        return "redirect:/candidatures/{candidature}";
    }

    /** L'offre peut être devenue illisible : l'étudiant revient à la liste avec l'explication. */
    @ExceptionHandler(RegleNonRespecteeException.class)
    public String expliquer(RegleNonRespecteeException refus, RedirectAttributes redirection) {
        redirection.addFlashAttribute("erreur", refus.getMessage());
        return "redirect:/offres";
    }
}
