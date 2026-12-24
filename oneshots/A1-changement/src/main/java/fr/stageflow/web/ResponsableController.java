package fr.stageflow.web;

import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.service.OffreService;
import fr.stageflow.service.TableauDeBordService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Espace du responsable de filière : validation des offres et tableau de bord. */
@Controller
@RequestMapping("/responsable")
public class ResponsableController {

    private static final String REDIRECTION_OFFRE = "redirect:/responsable/offres/";
    private static final String ATTR_MOTIF = "motif";

    private final OffreService offreService;
    private final TableauDeBordService tableauDeBordService;

    public ResponsableController(OffreService offreService, TableauDeBordService tableauDeBordService) {
        this.offreService = offreService;
        this.tableauDeBordService = tableauDeBordService;
    }

    @GetMapping("/tableau-de-bord")
    public String tableauDeBord(@UtilisateurCourant Utilisateur responsable, Model model) {
        model.addAttribute("tableau", tableauDeBordService.calculer(responsable));
        model.addAttribute("statutsOffre", StatutOffre.values());
        return "responsable/tableau-de-bord";
    }

    @GetMapping("/offres")
    public String offres(@RequestParam(required = false) StatutOffre statut,
                         @UtilisateurCourant Utilisateur responsable, Model model) {
        model.addAttribute("offres", offreService.listerPourResponsable(responsable, statut));
        model.addAttribute("statutChoisi", statut);
        model.addAttribute("statutsOffre", StatutOffre.values());
        model.addAttribute("filiere", responsable.getFiliere());
        return "responsable/offres";
    }

    @GetMapping("/offres/{id}")
    public String offre(@PathVariable Long id, @UtilisateurCourant Utilisateur responsable, Model model) {
        Offre offre = offreService.consulterPourResponsable(id, responsable);
        model.addAttribute("offre", offre);
        model.addAttribute("historique", offreService.historique(offre));
        model.addAttribute("motifMax", OffreService.MOTIF_MAX);
        if (!model.containsAttribute(ATTR_MOTIF)) {
            model.addAttribute(ATTR_MOTIF, "");
        }
        return "responsable/offre";
    }

    @PostMapping("/offres/{id}/publier")
    public String publier(@PathVariable Long id, @UtilisateurCourant Utilisateur responsable,
                          RedirectAttributes flash) {
        Actions.executer(flash, "Offre publiée : elle est visible des étudiants de la filière.",
                () -> offreService.publier(id, responsable));
        return REDIRECTION_OFFRE + id;
    }

    @PostMapping("/offres/{id}/refuser")
    public String refuser(@PathVariable Long id, @RequestParam(name = ATTR_MOTIF, required = false) String motif,
                          @UtilisateurCourant Utilisateur responsable, RedirectAttributes flash) {
        boolean refusee = Actions.executer(flash, "Offre refusée : elle est revenue en brouillon.",
                () -> offreService.refuser(id, responsable, motif)).isPresent();
        if (!refusee) {
            flash.addFlashAttribute(ATTR_MOTIF, motif);
        }
        return REDIRECTION_OFFRE + id;
    }
}
