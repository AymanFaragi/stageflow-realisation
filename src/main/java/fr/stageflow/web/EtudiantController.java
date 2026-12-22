package fr.stageflow.web;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.service.CandidatureService;
import fr.stageflow.service.CandidaturesClosesException;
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

/**
 * Espace de l'étudiant : offres de sa filière et ses candidatures (EF-05, EF-06, EF-08, EF-09).
 */
@Controller
@RequestMapping("/etudiant")
public class EtudiantController {

    private static final String REDIRECTION_CANDIDATURE = "redirect:/etudiant/candidatures/";

    private final OffreService offreService;
    private final CandidatureService candidatureService;

    public EtudiantController(OffreService offreService, CandidatureService candidatureService) {
        this.offreService = offreService;
        this.candidatureService = candidatureService;
    }

    @GetMapping("/offres")
    public String offres(Utilisateur acteur, @RequestParam(required = false) String motCle,
                         @RequestParam(required = false) String lieu, Model model) {
        model.addAttribute("offres", offreService.rechercherPourEtudiant(acteur, motCle, lieu));
        model.addAttribute("motCle", motCle);
        model.addAttribute("lieu", lieu);
        model.addAttribute("filiere", acteur.getFiliere());
        return "etudiant/offres";
    }

    @GetMapping("/offres/{id}")
    public String offre(Utilisateur acteur, @PathVariable Long id, Model model) {
        return afficherOffre(acteur, id, model, new CandidatureForm());
    }

    @PostMapping("/offres/{id}/candidater")
    public String candidater(Utilisateur acteur, @PathVariable Long id,
                             @Valid @ModelAttribute("candidatureForm") CandidatureForm form, BindingResult erreurs,
                             Model model, RedirectAttributes attributs) {
        if (erreurs.hasErrors()) {
            return afficherOffre(acteur, id, model, form);
        }
        try {
            Candidature candidature = candidatureService.candidater(acteur, id, form.getLettreMotivation());
            attributs.addFlashAttribute(Messages.SUCCES, "Candidature envoyée.");
            return REDIRECTION_CANDIDATURE + candidature.getId();
        } catch (CandidaturesClosesException e) {
            // l'offre n'est plus visible par l'étudiant : retour à la liste avec le motif
            attributs.addFlashAttribute(Messages.ERREUR, e.getMessage());
            return "redirect:/etudiant/offres";
        } catch (RegleMetierException e) {
            erreurs.reject("regle", e.getMessage());
            return afficherOffre(acteur, id, model, form);
        }
    }

    @GetMapping("/candidatures")
    public String candidatures(Utilisateur acteur, Model model) {
        model.addAttribute("candidatures", candidatureService.mesCandidatures(acteur));
        return "etudiant/candidatures";
    }

    @GetMapping("/candidatures/{id}")
    public String candidature(Utilisateur acteur, @PathVariable Long id, Model model) {
        Candidature candidature = candidatureService.consulterPourEtudiant(acteur, id);
        model.addAttribute("candidature", candidature);
        model.addAttribute("historique", candidatureService.historique(candidature));
        return "etudiant/candidature";
    }

    @PostMapping("/candidatures/{id}/retirer")
    public String retirer(Utilisateur acteur, @PathVariable Long id, RedirectAttributes attributs) {
        Messages.executer(attributs, () -> candidatureService.retirer(acteur, id), "Candidature retirée.");
        return REDIRECTION_CANDIDATURE + id;
    }

    @PostMapping("/candidatures/{id}/accepter")
    public String accepter(Utilisateur acteur, @PathVariable Long id, RedirectAttributes attributs) {
        Messages.executer(attributs, () -> candidatureService.accepter(acteur, id),
                "Stage accepté : vos autres candidatures actives ont été retirées.");
        return REDIRECTION_CANDIDATURE + id;
    }

    private String afficherOffre(Utilisateur acteur, Long id, Model model, CandidatureForm form) {
        Offre offre = offreService.consulterPourEtudiant(acteur, id);
        model.addAttribute("offre", offre);
        model.addAttribute("candidature", candidatureService.candidatureSurOffre(acteur, offre));
        model.addAttribute("candidatureForm", form);
        return "etudiant/offre";
    }
}
