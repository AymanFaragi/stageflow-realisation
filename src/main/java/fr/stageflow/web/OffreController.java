package fr.stageflow.web;

import fr.stageflow.application.OffreService;
import fr.stageflow.application.UtilisateurConnecte;
import fr.stageflow.domaine.RechercheOffre;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/offres")
public class OffreController {

    private final OffreService offres;

    public OffreController(OffreService offres) {
        this.offres = offres;
    }

    @GetMapping
    public String rechercher(@RequestParam(required = false) String motCle,
            @RequestParam(required = false) String lieu,
            @AuthenticationPrincipal UtilisateurConnecte utilisateur, Model modele) {
        RechercheOffre recherche = new RechercheOffre(motCle, lieu);
        modele.addAttribute("recherche", recherche);
        modele.addAttribute("offres", offres.rechercher(recherche, utilisateur));
        return "offres/liste";
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable Long id, @AuthenticationPrincipal UtilisateurConnecte utilisateur,
            Model modele) {
        modele.addAttribute("offre", offres.consulter(id, utilisateur));
        return "offres/detail";
    }
}
