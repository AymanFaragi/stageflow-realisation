package fr.stageflow.web;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TransitionInterditeException;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.service.CandidatureService;
import fr.stageflow.service.OffreService;
import fr.stageflow.service.RegleMetierException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Espace du tuteur entreprise : offres de son entreprise et candidatures reçues. */
@Controller
@RequestMapping("/tuteur")
public class TuteurController {

    private static final String VUE_FORMULAIRE = "tuteur/offre-formulaire";
    private static final String REDIRECTION_OFFRE = "redirect:/tuteur/offres/";
    private static final String ATTR_FORM = "offreForm";

    private final OffreService offreService;
    private final CandidatureService candidatureService;

    public TuteurController(OffreService offreService, CandidatureService candidatureService) {
        this.offreService = offreService;
        this.candidatureService = candidatureService;
    }

    @GetMapping("/offres")
    public String offres(@UtilisateurCourant Utilisateur tuteur, Model model) {
        model.addAttribute("offres", offreService.listerPourTuteur(tuteur));
        return "tuteur/offres";
    }

    @GetMapping("/offres/nouvelle")
    public String nouvelleOffre(Model model) {
        OffreForm form = new OffreForm();
        form.setDureeSemaines(8);
        form.setNombrePostes(1);
        return formulaire(model, form, null);
    }

    @PostMapping("/offres")
    public String creer(@UtilisateurCourant Utilisateur tuteur,
                        @Valid @ModelAttribute(ATTR_FORM) OffreForm form, BindingResult erreurs,
                        Model model, RedirectAttributes flash) {
        if (erreurs.hasErrors()) {
            return formulaire(model, form, null);
        }
        try {
            Offre offre = offreService.creer(tuteur, form.versDonnees());
            flash.addFlashAttribute(Actions.SUCCES, "Offre créée en brouillon.");
            return REDIRECTION_OFFRE + offre.getId();
        } catch (RegleMetierException | TransitionInterditeException e) {
            model.addAttribute(Actions.ERREUR, e.getMessage());
            return formulaire(model, form, null);
        }
    }

    @GetMapping("/offres/{id}")
    public String offre(@PathVariable Long id, @UtilisateurCourant Utilisateur tuteur, Model model) {
        Offre offre = offreService.consulterPourTuteur(id, tuteur);
        model.addAttribute("offre", offre);
        model.addAttribute("candidatures", candidatureService.listerPourOffre(offre, tuteur));
        model.addAttribute("historique", offreService.historique(offre));
        return "tuteur/offre";
    }

    @GetMapping("/offres/{id}/modifier")
    public String modifierFormulaire(@PathVariable Long id, @UtilisateurCourant Utilisateur tuteur,
                                     Model model, RedirectAttributes flash) {
        Offre offre = offreService.consulterPourTuteur(id, tuteur);
        if (offre.getStatut() != StatutOffre.BROUILLON) {
            flash.addFlashAttribute(Actions.ERREUR, "Seule une offre en brouillon peut être modifiée.");
            return REDIRECTION_OFFRE + id;
        }
        return formulaire(model, OffreForm.depuis(offre), offre);
    }

    @PostMapping("/offres/{id}")
    public String modifier(@PathVariable Long id, @UtilisateurCourant Utilisateur tuteur,
                           @Valid @ModelAttribute(ATTR_FORM) OffreForm form, BindingResult erreurs,
                           Model model, RedirectAttributes flash) {
        Offre offre = offreService.consulterPourTuteur(id, tuteur);
        if (erreurs.hasErrors()) {
            return formulaire(model, form, offre);
        }
        try {
            offreService.modifier(id, tuteur, form.versDonnees());
            flash.addFlashAttribute(Actions.SUCCES, "Offre enregistrée.");
            return REDIRECTION_OFFRE + id;
        } catch (RegleMetierException | TransitionInterditeException e) {
            model.addAttribute(Actions.ERREUR, e.getMessage());
            return formulaire(model, form, offre);
        }
    }

    @PostMapping("/offres/{id}/soumettre")
    public String soumettre(@PathVariable Long id, @UtilisateurCourant Utilisateur tuteur,
                            RedirectAttributes flash) {
        Actions.executer(flash, "Offre soumise au responsable de filière.",
                () -> offreService.soumettre(id, tuteur));
        return REDIRECTION_OFFRE + id;
    }

    @GetMapping("/candidatures/{id}")
    public String candidature(@PathVariable Long id, @UtilisateurCourant Utilisateur tuteur, Model model) {
        Candidature candidature = candidatureService.consulterPourTuteur(id, tuteur);
        model.addAttribute("candidature", candidature);
        model.addAttribute("historique", candidatureService.historique(candidature));
        return "tuteur/candidature";
    }

    @PostMapping("/candidatures/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutCandidature statut,
                                @UtilisateurCourant Utilisateur tuteur, RedirectAttributes flash) {
        Actions.executer(flash, "Candidature passée au statut « " + statut.getLibelle() + " ».",
                () -> candidatureService.changerStatutParTuteur(id, tuteur, statut));
        return "redirect:/tuteur/candidatures/" + id;
    }

    private String formulaire(Model model, OffreForm form, Offre offre) {
        model.addAttribute(ATTR_FORM, form);
        model.addAttribute("offre", offre);
        model.addAttribute("filieres", offreService.filieres());
        return VUE_FORMULAIRE;
    }
}
