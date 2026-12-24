package fr.stageflow.config;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.EntrepriseRepository;
import fr.stageflow.repository.FiliereRepository;
import fr.stageflow.repository.UtilisateurRepository;
import fr.stageflow.service.CandidatureService;
import fr.stageflow.service.DonneesOffre;
import fr.stageflow.service.OffreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Charge les données de démonstration fictives au démarrage (EF-01, ENF-03).
 * Les offres et candidatures sont créées via les services métier, ce qui produit
 * un historique cohérent. Les comptes partagent un mot de passe de démonstration dont seule
 * l'empreinte BCrypt est configurée (aucun mot de passe en clair dans le dépôt).
 */
@Component
@ConditionalOnProperty(name = "stageflow.demo.enabled", havingValue = "true", matchIfMissing = true)
public class DonneesDemo implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DonneesDemo.class);
    private static final String LYON = "Lyon";
    private static final String PARIS = "Paris";

    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;
    private final UtilisateurRepository utilisateurs;
    private final OffreService offreService;
    private final CandidatureService candidatureService;
    private final String empreinte;

    public DonneesDemo(FiliereRepository filieres, EntrepriseRepository entreprises,
                       UtilisateurRepository utilisateurs, OffreService offreService,
                       CandidatureService candidatureService,
                       @Value("${stageflow.demo.empreinte-mot-de-passe}") String empreinte) {
        this.filieres = filieres;
        this.entreprises = entreprises;
        this.utilisateurs = utilisateurs;
        this.offreService = offreService;
        this.candidatureService = candidatureService;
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

        Offre java = publiee(tuteurNebula, respInfo, new DonneesOffre("Développeur Java / Spring",
                "Participation au développement d'une application web de gestion de planning en Java 21 "
                        + "et Spring Boot, au sein d'une équipe agile de six personnes.",
                info.getId(), 12, LYON, 2));
        Offre data = publiee(tuteurComptoir, respInfo, new DonneesOffre("Analyste de données junior",
                "Mise en place de tableaux de bord et nettoyage de données de ventes (SQL, Python).",
                info.getId(), 16, PARIS, 1));
        Offre support = publiee(tuteurComptoir, respInfo, new DonneesOffre("Support informatique utilisateurs",
                "Assistance aux utilisateurs, gestion du parc informatique et rédaction de procédures.",
                info.getId(), 8, PARIS, 1));
        Offre linux = offreService.creer(tuteurNebula, new DonneesOffre("Administrateur systèmes Linux",
                "Automatisation du déploiement de serveurs avec Ansible et supervision.",
                info.getId(), 10, "Rennes", 1));
        offreService.soumettre(tuteurNebula, linux.getId());
        offreService.creer(tuteurNebula, new DonneesOffre("Application mobile de réservation",
                "Conception d'une application mobile de réservation de salles de réunion.",
                info.getId(), 8, LYON, 1));

        Offre compta = publiee(tuteurComptoir, respGea, new DonneesOffre("Assistant comptable",
                "Saisie des écritures, rapprochements bancaires et préparation de la clôture annuelle.",
                gea.getId(), 10, "Nantes", 2));
        Offre controle = offreService.creer(tuteurNebula, new DonneesOffre("Assistant contrôle de gestion",
                "Suivi budgétaire mensuel et analyse des écarts avec les responsables d'équipe.",
                gea.getId(), 12, LYON, 1));
        offreService.soumettre(tuteurNebula, controle.getId());
        Offre communication = offreService.creer(tuteurComptoir, new DonneesOffre("Chargé de communication",
                "Animation des réseaux sociaux et rédaction de la lettre d'information.",
                gea.getId(), 8, "Bordeaux", 1));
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
