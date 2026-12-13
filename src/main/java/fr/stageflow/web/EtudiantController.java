package fr.stageflow.web;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.service.CandidatureService;
import fr.stageflow.service.OffreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Espace étudiant : offres de sa filière et candidatures personnelles. */
@Controller
@RequestMapping("/etudiant")
public class EtudiantController {

    private static final String ATTR_LETTRE = "lettreMotivation";

    private final OffreService offreService;
    private final CandidatureService candidatureService;

    public EtudiantController(OffreService offreService, CandidatureService candidatureService) {
        this.offreService = offreService;
        this.candidatureService = candidatureService;
    }

    @GetMapping("/offres")
    public String offres(@RequestParam(required = false) String motCle,
                         @RequestParam(required = false) String lieu,
                         @UtilisateurCourant Utilisateur etudiant, Model model) {
        Set<Long> offresCandidatees = candidatureService.listerPourEtudiant(etudiant).stream()
                .map(c -> c.getOffre().getId())
                .collect(Collectors.toSet());
        model.addAttribute("offres", offreService.rechercherPourEtudiant(etudiant, motCle, lieu));
        model.addAttribute("offresCandidatees", offresCandidatees);
        model.addAttribute("motCle", motCle);
        model.addAttribute("lieu", lieu);
        model.addAttribute("filiere", etudiant.getFiliere());
        return "etudiant/offres";
    }

    @GetMapping("/offres/{id}")
    public String offre(@PathVariable Long id, @UtilisateurCourant Utilisateur etudiant, Model model) {
        Offre offre = offreService.consulterPourEtudiant(id, etudiant);
        Optional<Candidature> candidature = candidatureService.trouverPourOffre(offre, etudiant);
        model.addAttribute("offre", offre);
        model.addAttribute("candidature", candidature.orElse(null));
        model.addAttribute("peutCandidater", candidature.isEmpty() && offre.getStatut() == StatutOffre.PUBLIEE);
        model.addAttribute("candidaturesActives", candidatureService.compterActives(etudiant));
        model.addAttribute("maxActives", CandidatureService.MAX_CANDIDATURES_ACTIVES);
        model.addAttribute("lettreMax", CandidatureService.LETTRE_MAX);
        if (!model.containsAttribute(ATTR_LETTRE)) {
            model.addAttribute(ATTR_LETTRE, "");
        }
        return "etudiant/offre";
    }

    @PostMapping("/offres/{id}/candidater")
    public String candidater(@PathVariable Long id,
                             @RequestParam(name = ATTR_LETTRE, required = false) String lettreMotivation,
                             @UtilisateurCourant Utilisateur etudiant, RedirectAttributes flash) {
        Optional<Candidature> creee = Actions.executer(flash, "Votre candidature a été envoyée.",
                () -> candidatureService.candidater(id, etudiant, lettreMotivation));
        if (creee.isPresent()) {
            return "redirect:/etudiant/candidatures/" + creee.get().getId();
        }
        flash.addFlashAttribute(ATTR_LETTRE, lettreMotivation);
        return "redirect:/etudiant/offres/" + id;
    }

    @GetMapping("/candidatures")
    public String candidatures(@UtilisateurCourant Utilisateur etudiant, Model model) {
        model.addAttribute("candidatures", candidatureService.listerPourEtudiant(etudiant));
        model.addAttribute("candidaturesActives", candidatureService.compterActives(etudiant));
        model.addAttribute("maxActives", CandidatureService.MAX_CANDIDATURES_ACTIVES);
        return "etudiant/candidatures";
    }

    @GetMapping("/candidatures/{id}")
    public String candidature(@PathVariable Long id, @UtilisateurCourant Utilisateur etudiant, Model model) {
        Candidature candidature = candidatureService.consulterPourEtudiant(id, etudiant);
        model.addAttribute("candidature", candidature);
        model.addAttribute("historique", candidatureService.historique(candidature));
        return "etudiant/candidature";
    }

    @PostMapping("/candidatures/{id}/retirer")
    public String retirer(@PathVariable Long id, @UtilisateurCourant Utilisateur etudiant,
                          RedirectAttributes flash) {
        Actions.executer(flash, "Candidature retirée.", () -> candidatureService.retirer(id, etudiant));
        return "redirect:/etudiant/candidatures/" + id;
    }

    @PostMapping("/candidatures/{id}/accepter")
    public String accepter(@PathVariable Long id, @UtilisateurCourant Utilisateur etudiant,
                           RedirectAttributes flash) {
        Actions.executer(flash, "Félicitations : stage accepté. Vos autres candidatures actives ont été retirées.",
                () -> candidatureService.accepter(id, etudiant));
        return "redirect:/etudiant/candidatures/" + id;
    }
}
