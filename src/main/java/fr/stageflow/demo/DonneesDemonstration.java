package fr.stageflow.demo;

import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.EntrepriseRepository;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.HistoriqueStatutRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.repository.UtilisateurRepository;
import fr.stageflow.service.CandidatureService;
import fr.stageflow.service.HistoriqueService;
import fr.stageflow.service.OffreDonnees;
import fr.stageflow.service.OffreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;

/**
 * Données de démonstration entièrement fictives, chargées au démarrage si la base est vide.
 * Les offres et candidatures sont créées via les services métier : leurs historiques sont
 * donc cohérents avec les règles de gestion.
 * <p>
 * Les dates limites de candidature sont calculées à partir de la date du jour. Pour obtenir une
 * offre publiée dont la date limite est déjà passée et qui a reçu une candidature, on « rejoue »
 * sa vie antérieure avec les mêmes services réglés sur une horloge décalée dans le passé :
 * la soumission, la publication et la candidature ont donc respecté la date limite au moment
 * où elles ont eu lieu, et l'historique porte ces dates passées.
 */
@Component
@ConditionalOnProperty(name = "stageflow.demo.enabled", havingValue = "true", matchIfMissing = true)
public class DonneesDemonstration implements ApplicationRunner {

    /**
     * Empreinte BCrypt du mot de passe commun aux comptes de démonstration
     * (le mot de passe lui-même n'est indiqué que dans le README).
     */
    static final String EMPREINTE_DEMO = "$2a$10$jr8EkWa8Vc7J77Xv/F2hwuVSqHUDNMnRZTOfCmljRYP0TZbqCLZ6y";

    private static final Logger LOG = LoggerFactory.getLogger(DonneesDemonstration.class);

    /** Ancienneté de la vie « rejouée » de l'offre dont la date limite est passée. */
    static final Duration RECUL_OFFRE_CLOSE = Duration.ofDays(30);
    /** Nombre de jours écoulés depuis la date limite de l'offre close. */
    static final int JOURS_DEPUIS_DATE_LIMITE = 5;

    private final FiliereRepository filiereRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final OffreRepository offreRepository;
    private final CandidatureRepository candidatureRepository;
    private final HistoriqueStatutRepository historiqueRepository;
    private final OffreService offreService;
    private final CandidatureService candidatureService;
    private final Clock horloge;

    @SuppressWarnings("java:S107") // dépendances nécessaires pour rejouer le passé avec les vrais services
    public DonneesDemonstration(FiliereRepository filiereRepository, EntrepriseRepository entrepriseRepository,
                                UtilisateurRepository utilisateurRepository, OffreRepository offreRepository,
                                CandidatureRepository candidatureRepository,
                                HistoriqueStatutRepository historiqueRepository, OffreService offreService,
                                CandidatureService candidatureService, Clock horloge) {
        this.filiereRepository = filiereRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.offreRepository = offreRepository;
        this.candidatureRepository = candidatureRepository;
        this.historiqueRepository = historiqueRepository;
        this.offreService = offreService;
        this.candidatureService = candidatureService;
        this.horloge = horloge;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (utilisateurRepository.count() > 0) {
            LOG.info("Base déjà alimentée : données de démonstration non rechargées.");
            return;
        }
        charger();
        LOG.info("Données de démonstration fictives chargées.");
    }

    private void charger() {
        LocalDate aujourdhui = LocalDate.now(horloge);
        Filiere info = filiereRepository.save(new Filiere("INFO", "Informatique"));
        Filiere gea = filiereRepository.save(new Filiere("GEA", "Gestion des entreprises et des administrations"));

        Entreprise nordtech = entrepriseRepository.save(new Entreprise("Nordtech Solutions"));
        Entreprise valoris = entrepriseRepository.save(new Entreprise("Valoris Conseil"));

        Utilisateur respInfo = utilisateur(Utilisateur.responsable("helene.rousseau", EMPREINTE_DEMO, "Hélène", "Rousseau", info));
        Utilisateur respGea = utilisateur(Utilisateur.responsable("marc.fontaine", EMPREINTE_DEMO, "Marc", "Fontaine", gea));

        Utilisateur julien = utilisateur(Utilisateur.tuteur("julien.mercier", EMPREINTE_DEMO, "Julien", "Mercier", nordtech));
        utilisateur(Utilisateur.tuteur("lucas.faure", EMPREINTE_DEMO, "Lucas", "Faure", nordtech));
        Utilisateur sophie = utilisateur(Utilisateur.tuteur("sophie.garnier", EMPREINTE_DEMO, "Sophie", "Garnier", valoris));

        Utilisateur alice = utilisateur(Utilisateur.etudiant("alice.martin", EMPREINTE_DEMO, "Alice", "Martin", info));
        Utilisateur bruno = utilisateur(Utilisateur.etudiant("bruno.petit", EMPREINTE_DEMO, "Bruno", "Petit", info));
        Utilisateur chloe = utilisateur(Utilisateur.etudiant("chloe.bernard", EMPREINTE_DEMO, "Chloé", "Bernard", info));
        utilisateur(Utilisateur.etudiant("dylan.robert", EMPREINTE_DEMO, "Dylan", "Robert", info));
        Utilisateur emma = utilisateur(Utilisateur.etudiant("emma.moreau", EMPREINTE_DEMO, "Emma", "Moreau", gea));
        Utilisateur farid = utilisateur(Utilisateur.etudiant("farid.benali", EMPREINTE_DEMO, "Farid", "Benali", gea));
        Utilisateur gaelle = utilisateur(Utilisateur.etudiant("gaelle.henry", EMPREINTE_DEMO, "Gaëlle", "Henry", gea));

        // --- Offres Nordtech (filière Informatique) ---
        Offre devJava = publiee(julien, respInfo, new OffreDonnees("Développeur Java / Spring Boot",
                "Au sein de l'équipe produit, vous participerez au développement d'une application web "
                        + "de gestion de flotte : API REST, tests automatisés et revue de code.",
                info.getId(), 12, "Lyon", 2, aujourdhui.plusDays(30)));
        offreService.soumettre(offreService.creer(julien, new OffreDonnees("Assistant DevOps",
                "Automatisation des déploiements, intégration continue et supervision des environnements.",
                info.getId(), 10, "Villeurbanne", 1, aujourdhui.plusDays(45))).getId(), julien);
        offreService.creer(julien, new OffreDonnees("Analyste de données",
                "Mise en place de tableaux de bord et fiabilisation des flux de données clients.",
                info.getId(), 16, "Paris", 1, aujourdhui.plusDays(60)));

        // --- Offres Valoris (GEA et Informatique) ---
        Offre controleGestion = publiee(sophie, respGea, new OffreDonnees("Assistant contrôle de gestion",
                "Participation à la clôture mensuelle, suivi budgétaire et analyse des écarts.",
                gea.getId(), 8, "Bordeaux", 1, aujourdhui.plusDays(20)));
        Offre comptable = publiee(sophie, respGea, new OffreDonnees("Assistant comptable",
                "Saisie et contrôle des pièces comptables, rapprochements bancaires, préparation du bilan.",
                gea.getId(), 10, "Bordeaux", 2, aujourdhui.plusDays(25)));
        Offre frontEnd = publiee(sophie, respInfo, new OffreDonnees("Développeur web front-end",
                "Refonte de l'extranet client : intégration des maquettes, accessibilité et performances.",
                info.getId(), 12, "Bordeaux", 1, aujourdhui.plusDays(14)));
        Offre rh = offreService.creer(sophie, new OffreDonnees("Chargé de communication RH",
                "Valorisation de la marque employeur et animation des réseaux sociaux.",
                gea.getId(), 8, "Nantes", 1, aujourdhui.plusDays(40)));
        offreService.soumettre(rh.getId(), sophie);
        offreService.refuser(rh.getId(), respGea,
                "Missions trop éloignées du programme de la filière : précisez la part gestion / administration.");

        // --- Candidatures ---
        String lettre = "Madame, Monsieur, votre offre correspond exactement au projet professionnel que je "
                + "construis depuis le début de ma formation. Je serais ravi(e) d'en discuter avec vous.";
        candidatureService.candidater(devJava.getId(), alice, lettre);
        var brunoJava = candidatureService.candidater(devJava.getId(), bruno, lettre);
        candidatureService.changerStatutParTuteur(brunoJava.getId(), julien, StatutCandidature.EN_ETUDE);
        var chloeJava = candidatureService.candidater(devJava.getId(), chloe, lettre);
        candidatureService.changerStatutParTuteur(chloeJava.getId(), julien, StatutCandidature.EN_ETUDE);
        candidatureService.changerStatutParTuteur(chloeJava.getId(), julien, StatutCandidature.RETENUE);

        var aliceFront = candidatureService.candidater(frontEnd.getId(), alice, lettre);
        candidatureService.changerStatutParTuteur(aliceFront.getId(), sophie, StatutCandidature.EN_ETUDE);
        candidatureService.candidater(frontEnd.getId(), chloe, lettre);

        // Emma accepte le stage de contrôle de gestion : l'offre devient pourvue,
        // la candidature de Farid est refusée automatiquement et sa candidature comptable retirée.
        var emmaGestion = candidatureService.candidater(controleGestion.getId(), emma, lettre);
        var faridGestion = candidatureService.candidater(controleGestion.getId(), farid, lettre);
        candidatureService.candidater(comptable.getId(), emma, lettre);
        candidatureService.changerStatutParTuteur(emmaGestion.getId(), sophie, StatutCandidature.EN_ETUDE);
        candidatureService.changerStatutParTuteur(emmaGestion.getId(), sophie, StatutCandidature.RETENUE);
        candidatureService.changerStatutParTuteur(faridGestion.getId(), sophie, StatutCandidature.EN_ETUDE);
        candidatureService.accepter(emmaGestion.getId(), emma);

        var gaelleComptable = candidatureService.candidater(comptable.getId(), gaelle, lettre);
        candidatureService.changerStatutParTuteur(gaelleComptable.getId(), sophie, StatutCandidature.EN_ETUDE);
        candidatureService.candidater(comptable.getId(), farid, lettre);

        offreCloseAvecCandidatureActive(julien, respInfo, bruno, info, aujourdhui, lettre);
    }

    /**
     * Offre Nordtech publiée il y a un mois, dont la date limite est passée depuis quelques jours :
     * elle n'est plus visible des étudiants, mais la candidature de Bruno, déposée avant la date
     * limite, reste active et continue d'être traitée (elle passe ici « en étude »).
     */
    private void offreCloseAvecCandidatureActive(Utilisateur tuteur, Utilisateur responsable, Utilisateur etudiant,
                                                 Filiere filiere, LocalDate aujourdhui, String lettre) {
        Clock passe = Clock.offset(horloge, RECUL_OFFRE_CLOSE.negated());
        HistoriqueService historiquePasse = new HistoriqueService(historiqueRepository, passe);
        OffreService offresPasse = new OffreService(offreRepository, filiereRepository, candidatureRepository,
                historiquePasse, passe);
        CandidatureService candidaturesPasse = new CandidatureService(candidatureRepository, offresPasse,
                historiquePasse, passe);

        Offre offre = offresPasse.creer(tuteur, new OffreDonnees("Développeur d'applications mobiles",
                "Conception d'une application mobile de suivi des interventions techniques, "
                        + "en lien avec l'équipe produit.",
                filiere.getId(), 12, "Lille", 1, aujourdhui.minusDays(JOURS_DEPUIS_DATE_LIMITE)));
        offresPasse.soumettre(offre.getId(), tuteur);
        offresPasse.publier(offre.getId(), responsable);
        var candidature = candidaturesPasse.candidater(offre.getId(), etudiant, lettre);

        // Après la date limite, la candidature déjà déposée est traitée normalement.
        candidatureService.changerStatutParTuteur(candidature.getId(), tuteur, StatutCandidature.EN_ETUDE);
    }

    private Utilisateur utilisateur(Utilisateur utilisateur) {
        return utilisateurRepository.save(utilisateur);
    }

    private Offre publiee(Utilisateur tuteur, Utilisateur responsable, OffreDonnees donnees) {
        Offre offre = offreService.creer(tuteur, donnees);
        offreService.soumettre(offre.getId(), tuteur);
        return offreService.publier(offre.getId(), responsable);
    }
}
