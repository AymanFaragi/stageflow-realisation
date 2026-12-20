package fr.stageflow.web;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Offre;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Espace du tuteur entreprise : offres de son entreprise et candidatures reçues (EF-03, EF-07).
 */
@Controller
@RequestMapping("/tuteur")
public class TuteurController {

    private static final String VUE_FORMULAIRE = "tuteur/offre-form";
    private static final String REDIRECTION_OFFRE = "redirect:/tuteur/offres/";
    private static final String REDIRECTION_CANDIDATURE = "redirect:/tuteur/candidatures/";

    private final OffreService offreService;
    private final CandidatureService candidatureService;

    public TuteurController(OffreService offreService, CandidatureService candidatureService) {
        this.offreService = offreService;
        this.candidatureService = candidatureService;
    }

    @GetMapping("/offres")
    public String offres(Utilisateur acteur, Model model) {
        model.addAttribute("offres", offreService.listerPourTuteur(acteur));
        return "tuteur/offres";
    }

    @GetMapping("/offres/nouvelle")
    public String nouvelleOffre(Model model) {
        return formulaire(model, new OffreForm(), null);
    }

    @PostMapping("/offres")
    public String creer(Utilisateur acteur, @Valid @ModelAttribute("offreForm") OffreForm form,
                        BindingResult erreurs, Model model, RedirectAttributes attributs) {
        if (erreurs.hasErrors()) {
            return formulaire(model, form, null);
        }
        try {
            Offre offre = offreService.creer(acteur, form.versDonnees());
            attributs.addFlashAttribute(Messages.SUCCES, "Offre créée en brouillon.");
            return REDIRECTION_OFFRE + offre.getId();
        } catch (RegleMetierException e) {
            erreurs.reject("regle", e.getMessage());
            return formulaire(model, form, null);
        }
    }

    @GetMapping("/offres/{id}")
    public String offre(Utilisateur acteur, @PathVariable Long id, Model model) {
        Offre offre = offreService.consulterPourTuteur(acteur, id);
        model.addAttribute("offre", offre);
        model.addAttribute("candidatures", candidatureService.candidaturesDeOffre(acteur, offre));
        model.addAttribute("historique", offreService.historique(offre));
        return "tuteur/offre";
    }

    @GetMapping("/offres/{id}/modifier")
    public String modifierFormulaire(Utilisateur acteur, @PathVariable Long id, Model model) {
        Offre offre = offreService.consulterPourTuteur(acteur, id);
        return formulaire(model, OffreForm.depuis(offre), offre);
    }

    @PostMapping("/offres/{id}/modifier")
    public String modifier(Utilisateur acteur, @PathVariable Long id,
                           @Valid @ModelAttribute("offreForm") OffreForm form, BindingResult erreurs,
                           Model model, RedirectAttributes attributs) {
        Offre offre = offreService.consulterPourTuteur(acteur, id);
        if (erreurs.hasErrors()) {
            return formulaire(model, form, offre);
        }
        try {
            offreService.modifier(acteur, id, form.versDonnees());
            attributs.addFlashAttribute(Messages.SUCCES, "Offre enregistrée.");
            return REDIRECTION_OFFRE + id;
        } catch (RegleMetierException e) {
            erreurs.reject("regle", e.getMessage());
            return formulaire(model, form, offre);
        }
    }

    @PostMapping("/offres/{id}/soumettre")
    public String soumettre(Utilisateur acteur, @PathVariable Long id, RedirectAttributes attributs) {
        Messages.executer(attributs, () -> offreService.soumettre(acteur, id),
                "Offre soumise au responsable de filière.");
        return REDIRECTION_OFFRE + id;
    }

    @GetMapping("/candidatures/{id}")
    public String candidature(Utilisateur acteur, @PathVariable Long id, Model model) {
        Candidature candidature = candidatureService.consulterPourTuteur(acteur, id);
        model.addAttribute("candidature", candidature);
        model.addAttribute("historique", candidatureService.historique(candidature));
        return "tuteur/candidature";
    }

    @PostMapping("/candidatures/{id}/en-etude")
    public String passerEnEtude(Utilisateur acteur, @PathVariable Long id, RedirectAttributes attributs) {
        Messages.executer(attributs, () -> candidatureService.passerEnEtude(acteur, id),
                "Candidature passée « en étude ».");
        return REDIRECTION_CANDIDATURE + id;
    }

    @PostMapping("/candidatures/{id}/retenir")
    public String retenir(Utilisateur acteur, @PathVariable Long id, RedirectAttributes attributs) {
        Messages.executer(attributs, () -> candidatureService.retenir(acteur, id), "Candidature retenue.");
        return REDIRECTION_CANDIDATURE + id;
    }

    @PostMapping("/candidatures/{id}/refuser")
    public String refuser(Utilisateur acteur, @PathVariable Long id, RedirectAttributes attributs) {
        Messages.executer(attributs, () -> candidatureService.refuser(acteur, id), "Candidature refusée.");
        return REDIRECTION_CANDIDATURE + id;
    }

    private String formulaire(Model model, OffreForm form, Offre offre) {
        model.addAttribute("offreForm", form);
        model.addAttribute("offre", offre);
        model.addAttribute("titrePage", offre == null ? "Nouvelle offre" : "Modifier l'offre");
        model.addAttribute("filieres", offreService.filieres());
        return VUE_FORMULAIRE;
    }
}
