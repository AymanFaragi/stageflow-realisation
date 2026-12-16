package fr.stageflow;

import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.Entreprise;
import fr.stageflow.domaine.Filiere;
import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.StatutOffre;
import fr.stageflow.domaine.Utilisateur;
import fr.stageflow.persistance.EntrepriseRepository;
import fr.stageflow.persistance.FiliereRepository;
import fr.stageflow.persistance.OffreRepository;
import fr.stageflow.persistance.UtilisateurRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Seul endroit où les tests créent leurs données. Toutes sont fictives. */
@TestComponent
public class JeuDeDonnees {

    /** Tiré au hasard à chaque lancement : aucun mot de passe n'est écrit dans le code. */
    public static final String MOT_DE_PASSE = UUID.randomUUID().toString();

    private final FiliereRepository filieres;
    private final EntrepriseRepository entreprises;
    private final UtilisateurRepository utilisateurs;
    private final OffreRepository offres;
    private final PasswordEncoder encodeur;
    private final JdbcTemplate jdbc;

    private Filiere informatique;
    private Filiere gestion;
    private Entreprise novatek;
    private Utilisateur paul;

    public JeuDeDonnees(FiliereRepository filieres, EntrepriseRepository entreprises,
            UtilisateurRepository utilisateurs, OffreRepository offres, PasswordEncoder encodeur,
            JdbcTemplate jdbc) {
        this.filieres = filieres;
        this.entreprises = entreprises;
        this.utilisateurs = utilisateurs;
        this.offres = offres;
        this.encodeur = encodeur;
        this.jdbc = jdbc;
    }

    /** Vide la base, puis crée deux filières, deux entreprises et des comptes de chaque rôle. */
    public void reinitialiser() {
        for (String table : new String[] {"changement_offre", "offre", "utilisateur", "filiere", "entreprise"}) {
            jdbc.execute("DELETE FROM " + table);
        }
        informatique = filieres.save(new Filiere("Informatique"));
        gestion = filieres.save(new Filiere("Gestion"));
        novatek = entreprises.save(new Entreprise("Novatek"));
        Entreprise alize = entreprises.save(new Entreprise("Alizé Conseil"));
        String hache = encodeur.encode(MOT_DE_PASSE);
        utilisateurs.save(new Utilisateur("lina.morel", "Lina", "Morel", hache, Role.ETUDIANT, informatique, null));
        paul = utilisateurs.save(
                new Utilisateur("paul.garnier", "Paul", "Garnier", hache, Role.TUTEUR, null, novatek));
        utilisateurs.save(new Utilisateur("nadia.leroux", "Nadia", "Leroux", hache, Role.TUTEUR, null, novatek));
        utilisateurs.save(new Utilisateur("marc.dubreuil", "Marc", "Dubreuil", hache, Role.TUTEUR, null, alize));
        utilisateurs.save(new Utilisateur("claire.fontaine", "Claire", "Fontaine", hache, Role.RESPONSABLE,
                informatique, null));
        utilisateurs.save(new Utilisateur("yves.marchand", "Yves", "Marchand", hache, Role.RESPONSABLE,
                gestion, null));
    }

    public Long offreInformatique(String titre, String description, String lieu, StatutOffre statut) {
        return offres.save(offre(titre, description, lieu, statut, informatique, novatek)).getId();
    }

    public Long offreGestion(String titre, StatutOffre statut) {
        return offres.save(offre(titre, "Missions variées", "Blois", statut, gestion, novatek)).getId();
    }

    /** Un brouillon de Novatek pour Informatique, créé par Paul avec son historique. */
    public Long brouillonDePaul(String titre) {
        ContenuOffre contenu = new ContenuOffre(titre, "Participer à un projet", 12, "Orléans", 2);
        return offres.save(Offre.creer(contenu, informatique, paul, Instant.now())).getId();
    }

    /** Une offre de Novatek soumise à Informatique, créée et soumise par Paul avec son historique. */
    public Long offreSoumise(String titre) {
        Offre offre = Offre.creer(new ContenuOffre(titre, "Participer à un projet", 12, "Orléans", 2),
                informatique, paul, Instant.now());
        offre.soumettre(paul, Instant.now());
        return offres.save(offre).getId();
    }

    public Long idInformatique() {
        return informatique.getId();
    }

    /** Une offre en mémoire, sans base. */
    public static Offre offre(String titre, String description, String lieu, StatutOffre statut, Filiere filiere,
            Entreprise entreprise) {
        return new Offre(new ContenuOffre(titre, description, 12, lieu, 2), filiere, entreprise, statut);
    }
}
