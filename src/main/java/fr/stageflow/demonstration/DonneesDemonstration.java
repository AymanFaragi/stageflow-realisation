package fr.stageflow.demonstration;

import static fr.stageflow.domaine.StatutOffre.POURVUE;
import static fr.stageflow.domaine.StatutOffre.PUBLIEE;

import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.EntrepriseRepository;
import fr.stageflow.persistance.FiliereRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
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

    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;
    private final UtilisateurRepository utilisateurs;
    private final OffreRepository offres;
    private final PasswordEncoder encodeur;
    private final String motDePasseChoisi;

    public DonneesDemonstration(FiliereRepository filieres, EntrepriseRepository entreprises,
            UtilisateurRepository utilisateurs, OffreRepository offres, PasswordEncoder encodeur,
            @Value("${STAGEFLOW_DEMO_PASSWORD:}") String motDePasseChoisi) {
        this.filieres = filieres;
        this.entreprises = entreprises;
        this.utilisateurs = utilisateurs;
        this.offres = offres;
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
        offres.saveAll(offres(informatique, gestion, novatek, alize, parIdentifiant));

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
                new Utilisateur("hugo.bernard", "Hugo", "Bernard", hache, Role.ETUDIANT, informatique, null),
                new Utilisateur("ines.caron", "Inès", "Caron", hache, Role.ETUDIANT, informatique, null),
                new Utilisateur("noe.lambert", "Noé", "Lambert", hache, Role.ETUDIANT, informatique, null),
                new Utilisateur("sacha.petit", "Sacha", "Petit", hache, Role.ETUDIANT, gestion, null),
                new Utilisateur("paul.garnier", "Paul", "Garnier", hache, Role.TUTEUR, null, novatek),
                new Utilisateur("nadia.leroux", "Nadia", "Leroux", hache, Role.TUTEUR, null, novatek),
                new Utilisateur("marc.dubreuil", "Marc", "Dubreuil", hache, Role.TUTEUR, null, alize),
                new Utilisateur("claire.fontaine", "Claire", "Fontaine", hache, Role.RESPONSABLE, informatique,
                        null),
                new Utilisateur("yves.marchand", "Yves", "Marchand", hache, Role.RESPONSABLE, gestion, null));
    }

    private static List<Offre> offres(Filiere informatique, Filiere gestion, Entreprise novatek,
            Entreprise alize, Map<String, Utilisateur> comptes) {
        Instant maintenant = Instant.now();
        Utilisateur paul = comptes.get("paul.garnier");
        Utilisateur nadia = comptes.get("nadia.leroux");
        Utilisateur marc = comptes.get("marc.dubreuil");
        return List.of(
                new Offre(new ContenuOffre("Développeur web",
                        "Créer les pages du site interne et corriger les anomalies signalées.", 12, TOURS, 2),
                        informatique, novatek, PUBLIEE),
                new Offre(new ContenuOffre("Testeur logiciel",
                        "Écrire et exécuter les scénarios de recette d'une application de gestion.", 10,
                        ORLEANS, 1), informatique, novatek, PUBLIEE),
                new Offre(new ContenuOffre("Administrateur réseau",
                        "Surveiller le réseau de l'agence et documenter son installation.", 16, "Blois", 1),
                        informatique, alize, PUBLIEE),
                new Offre(new ContenuOffre("Analyste de données",
                        "Préparer des tableaux de suivi à partir des données de vente.", 24, ORLEANS, 3),
                        informatique, alize, PUBLIEE),
                new Offre(new ContenuOffre("Intégrateur web",
                        "Transformer des maquettes en pages accessibles.", 8, "Bourges", 1),
                        informatique, novatek, PUBLIEE),
                new Offre(new ContenuOffre("Support technique",
                        "Répondre aux demandes des utilisateurs et suivre leur résolution.", 12, ORLEANS, 1),
                        informatique, novatek, POURVUE),
                soumise(new ContenuOffre("Développeur mobile",
                        "Ajouter des écrans à une application de prise de rendez-vous.", 20, TOURS, 2),
                        informatique, marc, maintenant.minus(6, ChronoUnit.DAYS)),
                Offre.creer(new ContenuOffre("Architecte cloud",
                        "Participer à la migration des serveurs.", 24, ORLEANS, 1),
                        informatique, paul, maintenant.minus(9, ChronoUnit.DAYS)),
                new Offre(new ContenuOffre("Assistanat comptable",
                        "Saisir les factures et préparer les rapprochements bancaires.", 8, "Blois", 1),
                        gestion, alize, PUBLIEE),
                soumise(new ContenuOffre("Contrôle de gestion",
                        "Suivre les budgets et expliquer les écarts.", 16, TOURS, 1),
                        gestion, nadia, maintenant.minus(4, ChronoUnit.DAYS)));
    }

    /** Une offre créée à la date donnée, puis soumise le lendemain par le même tuteur. */
    private static Offre soumise(ContenuOffre contenu, Filiere filiere, Utilisateur tuteur, Instant creation) {
        Offre offre = Offre.creer(contenu, filiere, tuteur, creation);
        offre.soumettre(tuteur, creation.plus(1, ChronoUnit.DAYS));
        return offre;
    }
}
