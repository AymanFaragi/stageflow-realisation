package fr.stageflow.web;

import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.service.OffreService;
import fr.stageflow.service.TableauDeBordService;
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
 * Espace du responsable de filière : validation des offres et tableau de bord (EF-04, EF-10).
 */
@Controller
@RequestMapping("/responsable")
public class ResponsableController {

    private static final String REDIRECTION_OFFRE = "redirect:/responsable/offres/";

    private final OffreService offreService;
    private final TableauDeBordService tableauDeBordService;

    public ResponsableController(OffreService offreService, TableauDeBordService tableauDeBordService) {
        this.offreService = offreService;
        this.tableauDeBordService = tableauDeBordService;
    }

    @GetMapping("/tableau-de-bord")
    public String tableauDeBord(Utilisateur acteur, Model model) {
        model.addAttribute("tableau", tableauDeBordService.calculer(acteur));
        model.addAttribute("filiere", acteur.getFiliere());
        model.addAttribute("statutsOffre", StatutOffre.values());
        model.addAttribute("statutsCandidature", StatutCandidature.values());
        return "responsable/tableau-de-bord";
    }

    @GetMapping("/offres")
    public String offres(Utilisateur acteur, Model model) {
        model.addAttribute("offres", offreService.listerPourResponsable(acteur));
        model.addAttribute("filiere", acteur.getFiliere());
        return "responsable/offres";
    }

    @GetMapping("/offres/{id}")
    public String offre(Utilisateur acteur, @PathVariable Long id, Model model) {
        return afficher(acteur, id, model, new RefusForm());
    }

    @PostMapping("/offres/{id}/publier")
    public String publier(Utilisateur acteur, @PathVariable Long id, RedirectAttributes attributs) {
        Messages.executer(attributs, () -> offreService.publier(acteur, id), "Offre publiée.");
        return REDIRECTION_OFFRE + id;
    }

    @PostMapping("/offres/{id}/refuser")
    public String refuser(Utilisateur acteur, @PathVariable Long id,
                          @Valid @ModelAttribute("refusForm") RefusForm form, BindingResult erreurs,
                          Model model, RedirectAttributes attributs) {
        if (erreurs.hasErrors()) {
            return afficher(acteur, id, model, form);
        }
        Messages.executer(attributs, () -> offreService.refuser(acteur, id, form.getMotif()),
                "Offre refusée : elle revient en brouillon.");
        return REDIRECTION_OFFRE + id;
    }

    private String afficher(Utilisateur acteur, Long id, Model model, RefusForm form) {
        Offre offre = offreService.consulterPourResponsable(acteur, id);
        model.addAttribute("offre", offre);
        model.addAttribute("historique", offreService.historique(offre));
        model.addAttribute("refusForm", form);
        return "responsable/offre";
    }
}
