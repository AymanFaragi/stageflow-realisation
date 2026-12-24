package fr.stageflow.web;

import fr.stageflow.application.CandidatureEntrepriseService;
import fr.stageflow.application.FiliereChoix;
import fr.stageflow.application.OffreAModifier;
import fr.stageflow.application.OffreEntrepriseService;
import fr.stageflow.application.UtilisateurConnecte;
import fr.stageflow.application.VersionPerimeeException;
import fr.stageflow.domaine.RegleNonRespecteeException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages du tuteur : les offres de son entreprise. */
@Controller
@RequestMapping("/entreprise/offres")
public class OffreEntrepriseController {

    private static final String VUE_FORMULAIRE = "entreprise/formulaire";
    private static final String VERS_OFFRE = "redirect:/entreprise/offres/{id}";
    private static final String FILIERES = "filieres";
    private static final String CHAMP_FILIERE = "filiereId";

    private final OffreEntrepriseService offres;
    private final CandidatureEntrepriseService candidatures;

    public OffreEntrepriseController(OffreEntrepriseService offres, CandidatureEntrepriseService candidatures) {
        this.offres = offres;
        this.candidatures = candidatures;
    }

    @GetMapping
    public String lister(@AuthenticationPrincipal UtilisateurConnecte tuteur, Model modele) {
        modele.addAttribute("offres", offres.lister(tuteur));
        return "entreprise/liste";
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte tuteur,
            Model modele) {
        modele.addAttribute("offre", offres.consulter(id, tuteur));
        modele.addAttribute("candidatures", candidatures.lister(id, tuteur));
        return "entreprise/detail";
    }

    @GetMapping("/nouvelle")
    public String preparerCreation(Model modele) {
        modele.addAttribute(FILIERES, offres.listerFilieres());
        modele.addAttribute(new OffreForm());
        return VUE_FORMULAIRE;
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute OffreForm formulaire, BindingResult erreurs,
            @AuthenticationPrincipal UtilisateurConnecte tuteur, Model modele, RedirectAttributes redirection) {
        if (!estValide(formulaire, erreurs, modele)) {
            return VUE_FORMULAIRE;
        }
        Long id = offres.creer(formulaire.contenu(), formulaire.getDateLimite(), formulaire.getFiliereId(), tuteur);
        redirection.addAttribute("id", id);
        return confirmer("Brouillon enregistré.", redirection);
    }

    @GetMapping("/{id}/modifier")
    public String preparerModification(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte tuteur,
            Model modele) {
        OffreAModifier offre = offres.lirePourModifier(id, tuteur);
        modele.addAttribute(FILIERES, offres.listerFilieres());
        modele.addAttribute(OffreForm.de(offre));
        modele.addAttribute("version", offre.version());
        return VUE_FORMULAIRE;
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @RequestParam long version,
            @Valid @ModelAttribute OffreForm formulaire, BindingResult erreurs,
            @AuthenticationPrincipal UtilisateurConnecte tuteur, Model modele, RedirectAttributes redirection) {
        modele.addAttribute("version", version);
        if (!estValide(formulaire, erreurs, modele)) {
            // Les droits et le statut passent avant les erreurs de saisie.
            offres.lirePourModifier(id, tuteur);
            return VUE_FORMULAIRE;
        }
        try {
            offres.modifier(id, version, formulaire.contenu(), formulaire.getDateLimite(), formulaire.getFiliereId(),
                    tuteur);
        } catch (VersionPerimeeException perimee) {
            modele.addAttribute("perimee", true);
            return VUE_FORMULAIRE;
        }
        return confirmer("Brouillon enregistré.", redirection);
    }

    @PostMapping("/{id}/soumettre")
    public String soumettre(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte tuteur,
            RedirectAttributes redirection) {
        offres.soumettre(id, tuteur);
        return confirmer("Offre soumise au responsable de la filière.", redirection);
    }

    /** L'offre reste lisible par le tuteur : il y revient avec l'explication. */
    @ExceptionHandler(RegleNonRespecteeException.class)
    public String expliquer(RegleNonRespecteeException refus, HttpServletRequest requete,
            RedirectAttributes redirection) {
        Map<?, ?> variables = (Map<?, ?>) requete.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        redirection.addAttribute("id", variables.get("id"));
        redirection.addFlashAttribute("erreur", refus.getMessage());
        return VERS_OFFRE;
    }

    private static String confirmer(String message, RedirectAttributes redirection) {
        redirection.addFlashAttribute("confirmation", message);
        return VERS_OFFRE;
    }

    /** Vérifie aussi que la filière reçue fait partie de celles proposées. */
    private boolean estValide(OffreForm formulaire, BindingResult erreurs, Model modele) {
        List<FiliereChoix> filieres = offres.listerFilieres();
        modele.addAttribute(FILIERES, filieres);
        boolean proposee = filieres.stream().anyMatch(choix -> choix.id().equals(formulaire.getFiliereId()));
        if (!proposee && !erreurs.hasFieldErrors(CHAMP_FILIERE)) {
            erreurs.rejectValue(CHAMP_FILIERE, "offre.filiere.obligatoire");
        }
        return !erreurs.hasErrors();
    }
}
