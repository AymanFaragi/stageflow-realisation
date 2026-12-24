package fr.stageflow.demonstration;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.Calendrier;
import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.CandidatureRepository;
import fr.stageflow.persistance.EntrepriseRepository;
import fr.stageflow.persistance.FiliereRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Crée au démarrage les données fictives de donnees.md § 6 et affiche les comptes dans la console (D-17). */
@Component
@ConditionalOnProperty("stageflow.demonstration.active")
public class DonneesDemonstration implements ApplicationRunner {

    private static final Logger JOURNAL = LoggerFactory.getLogger(DonneesDemonstration.class);
    private static final int OCTETS_ALEATOIRES = 8;
    private static final String ORLEANS = "Orléans";
    private static final String TOURS = "Tours";
    private static final String DEVELOPPEUR_WEB = "Développeur web";
    private static final String ANALYSTE_DONNEES = "Analyste de données";
    private static final String INTEGRATEUR_WEB = "Intégrateur web";
    private static final String ADMINISTRATEUR_RESEAU = "Administrateur réseau";
    private static final String SUPPORT_TECHNIQUE = "Support technique";
    private static final String INES = "ines.caron";
    private static final String HUGO = "hugo.bernard";
    private static final String PAUL = "paul.garnier";
    private static final String NADIA = "nadia.leroux";
    private static final String MARC = "marc.dubreuil";
    private static final String NOE = "noe.lambert";

    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;
    private final UtilisateurRepository utilisateurs;
    private final OffreRepository offres;
    private final CandidatureRepository candidatures;
    private final PasswordEncoder encodeur;
    private final String motDePasseChoisi;

    public DonneesDemonstration(FiliereRepository filieres, EntrepriseRepository entreprises,
            UtilisateurRepository utilisateurs, OffreRepository offres, CandidatureRepository candidatures,
            PasswordEncoder encodeur, @Value("${STAGEFLOW_DEMO_PASSWORD:}") String motDePasseChoisi) {
        this.filieres = filieres;
        this.entreprises = entreprises;
        this.utilisateurs = utilisateurs;
        this.offres = offres;
        this.candidatures = candidatures;
        this.encodeur = encodeur;
        this.motDePasseChoisi = motDePasseChoisi;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        boolean choisi = !motDePasseChoisi.isBlank();
        String motDePasse = choisi ? motDePasseChoisi : tirerAuHasard();

        Filiere informatique = filieres.save(new Filiere("Informatique"));
        Filiere gestion = filieres.save(new Filiere("Gestion"));
        Entreprise novatek = entreprises.save(new Entreprise("Novatek"));
        Entreprise alize = entreprises.save(new Entreprise("Alizé Conseil"));
        List<Utilisateur> comptes = utilisateurs.saveAll(
                comptes(encodeur.encode(motDePasse), informatique, gestion, novatek, alize));
        Map<String, Utilisateur> parIdentifiant = comptes.stream()
                .collect(Collectors.toMap(Utilisateur::getIdentifiant, Function.identity()));
        Map<String, Offre> parTitre = offres.saveAll(offres(informatique, gestion, parIdentifiant)).stream()
                .collect(Collectors.toMap(Offre::getTitre, Function.identity()));
        candidatures.saveAll(candidatures(parIdentifiant, parTitre));

        afficher(comptes, choisi ? "fixé par STAGEFLOW_DEMO_PASSWORD" : motDePasse);
    }

    private static String tirerAuHasard() {
        byte[] octets = new byte[OCTETS_ALEATOIRES];
        new SecureRandom().nextBytes(octets);
        return HexFormat.of().formatHex(octets);
    }

    private static void afficher(List<Utilisateur> comptes, String motDePasse) {
        String liste = comptes.stream()
                .map(compte -> "  %-16s %s".formatted(compte.getIdentifiant(), compte.getRole()))
                .collect(Collectors.joining(System.lineSeparator()));
        JOURNAL.info("Comptes de démonstration, tous fictifs :{}{}{}Mot de passe de démonstration : {}",
                System.lineSeparator(), liste, System.lineSeparator(), motDePasse);
    }

    private static List<Utilisateur> comptes(String hache, Filiere informatique, Filiere gestion,
            Entreprise novatek, Entreprise alize) {
        return List.of(
                new Utilisateur("lina.morel", "Lina", "Morel", hache, Role.ETUDIANT, informatique, null),
                new Utilisateur(HUGO, "Hugo", "Bernard", hache, Role.ETUDIANT, informatique, null),
                new Utilisateur(INES, "Inès", "Caron", hache, Role.ETUDIANT, informatique, null),
                new Utilisateur(NOE, "Noé", "Lambert", hache, Role.ETUDIANT, informatique, null),
                new Utilisateur("sacha.petit", "Sacha", "Petit", hache, Role.ETUDIANT, gestion, null),
                new Utilisateur(PAUL, "Paul", "Garnier", hache, Role.TUTEUR, null, novatek),
                new Utilisateur(NADIA, "Nadia", "Leroux", hache, Role.TUTEUR, null, novatek),
                new Utilisateur(MARC, "Marc", "Dubreuil", hache, Role.TUTEUR, null, alize),
                new Utilisateur("claire.fontaine", "Claire", "Fontaine", hache, Role.RESPONSABLE, informatique,
                        null),
                new Utilisateur("yves.marchand", "Yves", "Marchand", hache, Role.RESPONSABLE, gestion, null));
    }

    private static List<Offre> offres(Filiere informatique, Filiere gestion, Map<String, Utilisateur> comptes) {
        Utilisateur paul = comptes.get(PAUL);
        Utilisateur nadia = comptes.get(NADIA);
        Utilisateur marc = comptes.get(MARC);
        Utilisateur claire = comptes.get("claire.fontaine");
        Utilisateur yves = comptes.get("yves.marchand");
        // J est le jour du démarrage à l'heure de Paris : O3 a une date limite passée, à J−1 (C-01).
        LocalDate jour = Calendrier.jour(Instant.now());
        return List.of(
                publiee(new ContenuOffre(DEVELOPPEUR_WEB,
                        "Créer les pages du site interne et corriger les anomalies signalées.", 12, TOURS, 2),
                        jour.plusDays(30), informatique, paul, claire, ilYA(28)),
                publiee(new ContenuOffre("Testeur logiciel",
                        "Écrire et exécuter les scénarios de recette d'une application de gestion.", 10,
                        ORLEANS, 1), jour.plusDays(20), informatique, nadia, claire, ilYA(27)),
                publiee(new ContenuOffre(ADMINISTRATEUR_RESEAU,
                        "Surveiller le réseau de l'agence et documenter son installation.", 16, "Blois", 1),
                        jour.minusDays(1), informatique, marc, claire, ilYA(26)),
                publiee(new ContenuOffre(ANALYSTE_DONNEES,
                        "Préparer des tableaux de suivi à partir des données de vente.", 24, ORLEANS, 3),
                        jour.plusDays(45), informatique, marc, claire, ilYA(25)),
                publiee(new ContenuOffre(INTEGRATEUR_WEB,
                        "Transformer des maquettes en pages accessibles.", 8, "Bourges", 1),
                        jour.plusDays(15), informatique, paul, claire, ilYA(24)),
                publiee(new ContenuOffre(SUPPORT_TECHNIQUE,
                        "Répondre aux demandes des utilisateurs et suivre leur résolution.", 12, ORLEANS, 1),
                        jour.plusDays(30), informatique, paul, claire, ilYA(22)),
                soumise(new ContenuOffre("Développeur mobile",
                        "Ajouter des écrans à une application de prise de rendez-vous.", 20, TOURS, 2),
                        jour.plusDays(60), informatique, marc, ilYA(6)),
                refusee(new ContenuOffre("Architecte cloud",
                        "Participer à la migration des serveurs.", 24, ORLEANS, 1),
                        jour.plusDays(40), informatique, paul, claire, ilYA(9)),
                publiee(new ContenuOffre("Assistanat comptable",
                        "Saisir les factures et préparer les rapprochements bancaires.", 8, "Blois", 1),
                        jour.plusDays(30), gestion, marc, yves, ilYA(23)),
                soumise(new ContenuOffre("Contrôle de gestion",
                        "Suivre les budgets et expliquer les écarts.", 16, TOURS, 1),
                        jour.plusDays(50), gestion, nadia, ilYA(4)));
    }

    /**
     * Les candidatures de donnees.md § 6. Elles sont envoyées, puis les tuteurs les font avancer et Noé accepte le
     * stage de « Support technique », qui devient pourvue ; Hugo retire sa candidature à « Analyste de données ».
     */
    private static List<Candidature> candidatures(Map<String, Utilisateur> comptes, Map<String, Offre> offres) {
        Map<String, List<String>> titres = new LinkedHashMap<>();
        titres.put(INES, List.of(DEVELOPPEUR_WEB, "Testeur logiciel", ADMINISTRATEUR_RESEAU,
                ANALYSTE_DONNEES, INTEGRATEUR_WEB));
        titres.put(HUGO, List.of(ANALYSTE_DONNEES, INTEGRATEUR_WEB, SUPPORT_TECHNIQUE));
        titres.put(NOE, List.of(DEVELOPPEUR_WEB, SUPPORT_TECHNIQUE));
        titres.put("sacha.petit", List.of("Assistanat comptable"));
        List<Candidature> toutes = new ArrayList<>();
        int jours = 20;
        for (Map.Entry<String, List<String>> choix : titres.entrySet()) {
            List<Candidature> siennes = new ArrayList<>();
            for (String titre : choix.getValue()) {
                siennes.add(Candidature.envoyer(comptes.get(choix.getKey()), offres.get(titre),
                        "Bonjour, l'offre « %s » correspond à mon projet professionnel.".formatted(titre), siennes,
                        ilYA(jours)));
                jours--;
            }
            toutes.addAll(siennes);
        }
        traiter(toutes, comptes);
        return toutes;
    }

    /** Le retrait de Hugo, les décisions des tuteurs, puis l'acceptation de Noé, par les vraies actions, après tous les envois. */
    private static void traiter(List<Candidature> toutes, Map<String, Utilisateur> comptes) {
        Utilisateur paul = comptes.get(PAUL);
        Utilisateur nadia = comptes.get(NADIA);
        Candidature inesDeveloppeur = trouver(toutes, INES, DEVELOPPEUR_WEB);
        inesDeveloppeur.mettreEnEtude(nadia, ilYA(10));
        inesDeveloppeur.retenir(nadia, ilYA(8));
        trouver(toutes, INES, ADMINISTRATEUR_RESEAU).mettreEnEtude(comptes.get(MARC), ilYA(9));
        trouver(toutes, INES, INTEGRATEUR_WEB).mettreEnEtude(paul, ilYA(7));
        trouver(toutes, HUGO, ANALYSTE_DONNEES).retirer(ilYA(6));
        Candidature hugoIntegrateur = trouver(toutes, HUGO, INTEGRATEUR_WEB);
        hugoIntegrateur.mettreEnEtude(paul, ilYA(7));
        hugoIntegrateur.refuser(paul, ilYA(5));
        Candidature noeSupport = trouver(toutes, NOE, SUPPORT_TECHNIQUE);
        noeSupport.mettreEnEtude(paul, ilYA(4));
        noeSupport.retenir(paul, ilYA(3));
        trouver(toutes, HUGO, SUPPORT_TECHNIQUE).mettreEnEtude(nadia, ilYA(4));
        noeSupport.accepter(siennes(toutes, NOE), toutes.stream()
                .filter(candidature -> candidature.vise(noeSupport.getOffre())).toList(),
                ilYA(2));
    }

    private static List<Candidature> siennes(List<Candidature> toutes, String identifiant) {
        return toutes.stream().filter(candidature -> candidature.getEtudiant().getIdentifiant().equals(identifiant))
                .toList();
    }

    private static Candidature trouver(List<Candidature> toutes, String identifiant, String titre) {
        return toutes.stream()
                .filter(candidature -> candidature.getEtudiant().getIdentifiant().equals(identifiant)
                        && candidature.getOffre().getTitre().equals(titre))
                .findFirst().orElseThrow();
    }

    /** Une offre créée à la date donnée, puis soumise le lendemain par le même tuteur. */
    private static Offre soumise(ContenuOffre contenu, LocalDate dateLimite, Filiere filiere, Utilisateur tuteur,
            Instant creation) {
        Offre offre = Offre.creer(contenu, dateLimite, filiere, tuteur, creation);
        offre.soumettre(tuteur, creation.plus(1, ChronoUnit.DAYS));
        return offre;
    }

    /** Une offre soumise, puis publiée le surlendemain de sa création. */
    private static Offre publiee(ContenuOffre contenu, LocalDate dateLimite, Filiere filiere, Utilisateur tuteur,
            Utilisateur responsable, Instant creation) {
        Offre offre = soumise(contenu, dateLimite, filiere, tuteur, creation);
        offre.publier(responsable, creation.plus(2, ChronoUnit.DAYS));
        return offre;
    }

    /** Une offre soumise, puis refusée le surlendemain de sa création. */
    private static Offre refusee(ContenuOffre contenu, LocalDate dateLimite, Filiere filiere, Utilisateur tuteur,
            Utilisateur responsable, Instant creation) {
        Offre offre = soumise(contenu, dateLimite, filiere, tuteur, creation);
        offre.refuser("Préciser les missions confiées", responsable, creation.plus(2, ChronoUnit.DAYS));
        return offre;
    }

    private static Instant ilYA(int jours) {
        return Instant.now().minus(jours, ChronoUnit.DAYS);
    }
}
