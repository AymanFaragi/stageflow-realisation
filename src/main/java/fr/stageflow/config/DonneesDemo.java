package fr.stageflow.config;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.EntrepriseRepository;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.HistoriqueStatutRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.repository.UtilisateurRepository;
import fr.stageflow.service.CandidatureService;
import fr.stageflow.service.ControleAcces;
import fr.stageflow.service.DonneesOffre;
import fr.stageflow.service.HistoriqueService;
import fr.stageflow.service.OffreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;

/**
 * Charge les données de démonstration fictives au démarrage (EF-01, ENF-03).
 * Les offres et candidatures sont créées via les services métier, ce qui produit
 * un historique cohérent. Les comptes partagent un mot de passe de démonstration dont seule
 * l'empreinte BCrypt est configurée (aucun mot de passe en clair dans le dépôt).
 * <p>
 * Les dates limites de candidature sont calculées à partir de la date du jour. L'offre dont la date
 * limite est déjà passée est créée, soumise, publiée et a reçu sa candidature « dans le passé » : ces
 * opérations passent par des services utilisant une horloge reculée de {@value #JOURS_DANS_LE_PASSE}
 * jours, ce qui respecte les règles métier (on ne soumet pas une offre dont la date limite est passée)
 * et garde un historique daté de façon cohérente.
 */
@Component
@ConditionalOnProperty(name = "stageflow.demo.enabled", havingValue = "true", matchIfMissing = true)
public class DonneesDemo implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DonneesDemo.class);
    private static final String LYON = "Lyon";
    private static final String PARIS = "Paris";
    /** Ancienneté (en jours) de l'offre de démonstration dont la date limite est passée. */
    static final int JOURS_DANS_LE_PASSE = 40;
    /** Date limite de cette offre : passée depuis ce nombre de jours. */
    static final int JOURS_DEPUIS_DATE_LIMITE = 10;

    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;
    private final UtilisateurRepository utilisateurs;
    private final OffreService offreService;
    private final CandidatureService candidatureService;
    private final OffreService offreServicePasse;
    private final CandidatureService candidatureServicePasse;
    private final Clock horloge;
    private final String empreinte;

    @SuppressWarnings("java:S107") // dépendances nécessaires pour reconstituer des services « dans le passé »
    public DonneesDemo(FiliereRepository filieres, EntrepriseRepository entreprises,
                       UtilisateurRepository utilisateurs, OffreRepository offres,
                       CandidatureRepository candidatures, HistoriqueStatutRepository historiques,
                       OffreService offreService, CandidatureService candidatureService,
                       ControleAcces acces, Clock horloge,
                       @Value("${stageflow.demo.empreinte-mot-de-passe}") String empreinte) {
        this.filieres = filieres;
        this.entreprises = entreprises;
        this.utilisateurs = utilisateurs;
        this.offreService = offreService;
        this.candidatureService = candidatureService;
        Clock horlogePassee = Clock.offset(horloge, Duration.ofDays(-JOURS_DANS_LE_PASSE));
        HistoriqueService historiquePasse = new HistoriqueService(historiques, horlogePassee);
        this.offreServicePasse = new OffreService(offres, filieres, historiquePasse, acces, horlogePassee);
        this.candidatureServicePasse = new CandidatureService(candidatures, offres, historiquePasse, acces,
                horlogePassee);
        this.horloge = horloge;
        this.empreinte = empreinte;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (utilisateurs.count() > 0) {
            LOG.info("Données déjà présentes : chargement de la démonstration ignoré.");
            return;
        }
        Filiere info = filieres.save(new Filiere("INFO", "Informatique"));
        Filiere gea = filieres.save(new Filiere("GEA", "Gestion des entreprises et des administrations"));
        Entreprise nebula = entreprises.save(new Entreprise("Nébula Logiciels"));
        Entreprise comptoir = entreprises.save(new Entreprise("Comptoir Numérique Durand"));

        Utilisateur tuteurNebula = compte(Utilisateur.tuteur("tuteur.nebula", empreinte, "Hugo", "Marchal", nebula));
        Utilisateur tuteurComptoir = compte(Utilisateur.tuteur("tuteur.comptoir", empreinte, "Inès", "Rolland", comptoir));
        Utilisateur respInfo = compte(Utilisateur.responsable("resp.info", empreinte, "Claire", "Fontaine", info));
        Utilisateur respGea = compte(Utilisateur.responsable("resp.gea", empreinte, "Marc", "Leroux", gea));
        Utilisateur alice = compte(Utilisateur.etudiant("etu.alice", empreinte, "Alice", "Martin", info));
        Utilisateur bruno = compte(Utilisateur.etudiant("etu.bruno", empreinte, "Bruno", "Petit", info));
        Utilisateur chloe = compte(Utilisateur.etudiant("etu.chloe", empreinte, "Chloé", "Garnier", info));
        Utilisateur dylan = compte(Utilisateur.etudiant("etu.dylan", empreinte, "Dylan", "Moreau", info));
        Utilisateur emma = compte(Utilisateur.etudiant("etu.emma", empreinte, "Emma", "Lambert", gea));
        compte(Utilisateur.etudiant("etu.farid", empreinte, "Farid", "Benali", gea));

        LocalDate aujourdhui = LocalDate.now(horloge);

        // Offre publiée il y a 40 jours, dont la date limite est passée depuis 10 jours ; Alice y a
        // candidaté avant la date limite et sa candidature est toujours active (soumise).
        Offre integrateur = offreServicePasse.creer(tuteurNebula, new DonneesOffre("Intégrateur web accessible",
                "Intégration HTML/CSS de maquettes en respectant le RGAA, tests avec lecteur d'écran.",
                info.getId(), 10, "Marseille", 1, aujourdhui.minusDays(JOURS_DEPUIS_DATE_LIMITE)));
        offreServicePasse.soumettre(tuteurNebula, integrateur.getId());
        offreServicePasse.publier(respInfo, integrateur.getId());
        candidatureServicePasse.candidater(alice, integrateur.getId(),
                "L'accessibilité numérique est au cœur de mon projet professionnel.");

        Offre java = publiee(tuteurNebula, respInfo, new DonneesOffre("Développeur Java / Spring",
                "Participation au développement d'une application web de gestion de planning en Java 21 "
                        + "et Spring Boot, au sein d'une équipe agile de six personnes.",
                info.getId(), 12, LYON, 2, aujourdhui.plusDays(30)));
        Offre data = publiee(tuteurComptoir, respInfo, new DonneesOffre("Analyste de données junior",
                "Mise en place de tableaux de bord et nettoyage de données de ventes (SQL, Python).",
                info.getId(), 16, PARIS, 1, aujourdhui.plusDays(21)));
        Offre support = publiee(tuteurComptoir, respInfo, new DonneesOffre("Support informatique utilisateurs",
                "Assistance aux utilisateurs, gestion du parc informatique et rédaction de procédures.",
                info.getId(), 8, PARIS, 1, aujourdhui.plusDays(14)));
        Offre linux = offreService.creer(tuteurNebula, new DonneesOffre("Administrateur systèmes Linux",
                "Automatisation du déploiement de serveurs avec Ansible et supervision.",
                info.getId(), 10, "Rennes", 1, aujourdhui.plusDays(45)));
        offreService.soumettre(tuteurNebula, linux.getId());
        offreService.creer(tuteurNebula, new DonneesOffre("Application mobile de réservation",
                "Conception d'une application mobile de réservation de salles de réunion.",
                info.getId(), 8, LYON, 1, aujourdhui.plusDays(60)));

        Offre compta = publiee(tuteurComptoir, respGea, new DonneesOffre("Assistant comptable",
                "Saisie des écritures, rapprochements bancaires et préparation de la clôture annuelle.",
                gea.getId(), 10, "Nantes", 2, aujourdhui.plusDays(30)));
        Offre controle = offreService.creer(tuteurNebula, new DonneesOffre("Assistant contrôle de gestion",
                "Suivi budgétaire mensuel et analyse des écarts avec les responsables d'équipe.",
                gea.getId(), 12, LYON, 1, aujourdhui.plusDays(40)));
        offreService.soumettre(tuteurNebula, controle.getId());
        Offre communication = offreService.creer(tuteurComptoir, new DonneesOffre("Chargé de communication",
                "Animation des réseaux sociaux et rédaction de la lettre d'information.",
                gea.getId(), 8, "Bordeaux", 1, aujourdhui.plusDays(50)));
        offreService.soumettre(tuteurComptoir, communication.getId());
        offreService.refuser(respGea, communication.getId(),
                "Merci de préciser les missions et les compétences de gestion attendues.");

        // Candidatures dans différents états
        candidatureService.candidater(chloe, java.getId(),
                "Passionnée par le développement web, je souhaite rejoindre votre équipe.");
        Candidature chloeSupport = candidatureService.candidater(chloe, support.getId(),
                "J'ai été bénévole au service informatique de mon association étudiante.");
        candidatureService.passerEnEtude(tuteurComptoir, chloeSupport.getId());
        candidatureService.retenir(tuteurComptoir, chloeSupport.getId());
        candidatureService.accepter(chloe, chloeSupport.getId());

        candidatureService.candidater(alice, java.getId(),
                "Je maîtrise Java et Spring Boot grâce à mes projets de deuxième année.");
        Candidature aliceData = candidatureService.candidater(alice, data.getId(),
                "Les données me passionnent, j'ai suivi un module de statistiques avancées.");
        candidatureService.passerEnEtude(tuteurComptoir, aliceData.getId());

        Candidature brunoJava = candidatureService.candidater(bruno, java.getId(),
                "Mon projet tutoré portait sur une API REST en Spring Boot.");
        candidatureService.passerEnEtude(tuteurNebula, brunoJava.getId());
        candidatureService.retenir(tuteurNebula, brunoJava.getId());

        Candidature dylanData = candidatureService.candidater(dylan, data.getId(),
                "Je souhaite découvrir le métier d'analyste de données.");
        candidatureService.passerEnEtude(tuteurComptoir, dylanData.getId());
        candidatureService.refuser(tuteurComptoir, dylanData.getId());

        candidatureService.candidater(emma, compta.getId(),
                "Rigoureuse et organisée, je souhaite mettre en pratique mes cours de comptabilité.");

        LOG.info("Données de démonstration chargées : {} comptes.", utilisateurs.count());
    }

    private Utilisateur compte(Utilisateur utilisateur) {
        return utilisateurs.save(utilisateur);
    }

    private Offre publiee(Utilisateur tuteur, Utilisateur responsable, DonneesOffre donnees) {
        Offre offre = offreService.creer(tuteur, donnees);
        offreService.soumettre(tuteur, offre.getId());
        return offreService.publier(responsable, offre.getId());
    }
}
