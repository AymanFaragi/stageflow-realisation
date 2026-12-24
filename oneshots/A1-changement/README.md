# StageFlow Lite

Application web de centralisation des offres de stage et de suivi des candidatures, jusqu'à
l'attribution des postes. Elle est réalisée d'après l'expression du besoin [`besoin.md`](besoin.md).

- **Pile technique** : Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, Thymeleaf
  (rendu côté serveur), H2 en mémoire (PostgreSQL en option).
- **Interface** : entièrement en français, utilisable au clavier, sans JavaScript.

## Prérequis

- **JDK 21** (`java -version` doit afficher 21).
- Aucune installation de Maven n'est nécessaire : le wrapper `mvnw` / `mvnw.cmd` télécharge
  Maven 3.9.9 au premier lancement (accès Internet requis la première fois).

## Lancer l'application (une seule commande)

```bash
./mvnw spring-boot:run          # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run        # Windows (cmd ou PowerShell)
```

Ouvrez ensuite <http://localhost:8080>. La base H2 en mémoire est créée au démarrage et
alimentée avec les données de démonstration fictives ; elle est remise à zéro à chaque redémarrage.

Le port se change avec la variable d'environnement `PORT` (par exemple `PORT=9090`).

On peut aussi construire puis lancer le jar exécutable :

```bash
./mvnw package -DskipTests
java -jar target/stageflow-lite-1.0.0.jar
```

## Comptes de démonstration

Toutes les personnes, entreprises et offres sont fictives. **Mot de passe commun à tous les
comptes : `Stage2026!`**

| Rôle | Identifiant | Nom | Rattachement |
|---|---|---|---|
| Étudiant | `alice.martin` | Alice Martin | Filière Informatique |
| Étudiant | `bruno.petit` | Bruno Petit | Filière Informatique (candidature **en étude** sur une offre dont la date limite est passée) |
| Étudiant | `chloe.bernard` | Chloé Bernard | Filière Informatique (a une candidature **retenue**, à accepter) |
| Étudiant | `dylan.robert` | Dylan Robert | Filière Informatique (aucune candidature) |
| Étudiant | `emma.moreau` | Emma Moreau | Filière GEA (a déjà **accepté** un stage) |
| Étudiant | `farid.benali` | Farid Benali | Filière GEA |
| Étudiant | `gaelle.henry` | Gaëlle Henry | Filière GEA |
| Tuteur entreprise | `julien.mercier` | Julien Mercier | Nordtech Solutions |
| Tuteur entreprise | `lucas.faure` | Lucas Faure | Nordtech Solutions |
| Tuteur entreprise | `sophie.garnier` | Sophie Garnier | Valoris Conseil |
| Responsable de filière | `helene.rousseau` | Hélène Rousseau | Informatique (une offre **soumise** l'attend) |
| Responsable de filière | `marc.fontaine` | Marc Fontaine | GEA (Gestion des entreprises et des administrations) |

Le jeu de données couvre tous les statuts : offres en brouillon (dont une refusée avec motif),
soumise, publiées et pourvue ; candidatures soumises, en étude, retenue, refusée, retirée et acceptée.
Chaque offre a une date limite de candidature, calculée à partir de la date du jour. L'offre publiée
« Développeur d'applications mobiles » (Nordtech, Informatique, Lille) a une date limite passée depuis
5 jours : les étudiants ne la voient plus, mais la candidature de Bruno Petit, déposée avant la date
limite, est toujours active (en étude). Julien Mercier et Hélène Rousseau voient toujours l'offre.
Il est créé au démarrage par les services métier eux-mêmes, si bien que l'historique des
statuts est cohérent dès le départ.

Seule l'empreinte BCrypt du mot de passe figure dans le code
(`DonneesDemonstration.EMPREINTE_DEMO`). Le mot de passe en clair n'apparaît que dans ce README
et dans les tests, parce que l'énoncé demande d'y documenter les identifiants. Le chargement se
désactive avec `STAGEFLOW_DEMO=false`.

## Lancer les tests

```bash
./mvnw verify                    # tous les tests + rapport et contrôle de couverture JaCoCo
./mvnw test -Dgroups=unit        # tests unitaires seulement
./mvnw test -Dgroups=integration # tests d'intégration seulement
./mvnw test -Dgroups=e2e         # tests de bout en bout seulement
```

| Type | Classes | Contenu |
|---|---|---|
| Unitaires (`@Tag("unit")`) | `StatutsTest`, `EntitesTest`, `OffreServiceTest`, `CandidatureServiceTest`, `TableauDeBordServiceTest`, `OffreDonneesTest` | Cycles de vie, règles de gestion et contrôles d'accès des services, avec dépôts simulés (Mockito) |
| Intégration (`@Tag("integration")`) | `SecuriteIntegrationTest`, `ParcoursIntegrationTest`, `DepotsIntegrationTest` | Contexte Spring complet + H2 + Spring Security via MockMvc : connexion, refus d'accès (403), CSRF, parcours complet, historique, requêtes JPA, données de démonstration |
| Bout en bout (`@Tag("e2e")`) | `ParcoursNavigateurE2ETest` | Application démarrée sur un vrai port HTTP, pilotée par un navigateur sans interface (HtmlUnit) : parcours tuteur → responsable → étudiant → tuteur → étudiant → tableau de bord, page 403, connexion au clavier, étiquettes des champs |

- **Rapport de couverture** : `target/site/jacoco/index.html`. Le build échoue si la couverture
  des lignes de la logique métier (`fr.stageflow.domain` et `fr.stageflow.service`) passe sous
  60 % (ENF-02). Elle dépasse aujourd'hui 95 %.
- **SonarQube** : la couverture est transmise par `target/site/jacoco/jacoco.xml`. Pour lancer
  l'analyse (le jeton reste hors du dépôt) :
  `./mvnw verify sonar:sonar -Dsonar.host.url=<url> -Dsonar.token=<jeton>`

## Option PostgreSQL

Le profil `postgres` lit sa configuration dans des variables d'environnement, et aucun secret
n'est versionné :

```bash
STAGEFLOW_DB_URL=jdbc:postgresql://localhost:5432/stageflow \
STAGEFLOW_DB_USER=stageflow STAGEFLOW_DB_PASSWORD=... \
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

Le schéma est mis à jour automatiquement. Les données de démonstration ne sont chargées que si
la base est vide.

## Architecture

```
fr.stageflow
├── domain       Entités JPA et cycles de vie (StatutOffre, StatutCandidature, HistoriqueStatut…)
├── repository   Dépôts Spring Data JPA
├── service      Logique métier, contrôles d'accès (Autorisations), historisation, tableau de bord
├── security     Spring Security : formulaire de connexion, BCrypt, règles par rôle
├── web          Contrôleurs Thymeleaf par rôle, formulaires, gestion des erreurs
└── demo         Données de démonstration fictives
```

La sécurité (ENF-01) est assurée à deux niveaux, vérifiés à chaque requête :

1. **Spring Security** : authentification obligatoire, `/etudiant/**`, `/tuteur/**` et
   `/responsable/**` réservés au rôle correspondant, jeton CSRF exigé sur tous les formulaires,
   en-têtes de sécurité (CSP, etc.).
2. **Services métier** : chaque opération vérifie que l'utilisateur, relu en base, est
   propriétaire de la candidature, de l'entreprise de l'offre ou responsable de la filière ciblée
   (EF-02). Sinon, la réponse est une page « Accès refusé » (HTTP 403).

Les mots de passe sont stockés sous forme d'empreinte BCrypt. La console H2 est désactivée.

## Correspondance avec le besoin

| Exigence | Mise en œuvre |
|---|---|
| EF-01 | Connexion par formulaire (`/connexion`), 12 comptes fictifs, 2 filières, 2 entreprises |
| EF-02 | `SecurityConfig` + `Autorisations` (services), réponse 403 |
| EF-03 | Le tuteur crée et modifie une offre en brouillon, avec sa date limite de candidature, puis la soumet (`TuteurController`, `OffreService`). La soumission est refusée sans date limite ou si celle-ci est déjà passée |
| EF-04 | Le responsable publie l'offre, ou la refuse avec un motif obligatoire, et elle revient en brouillon |
| EF-05 | Recherche par mot-clé (titre et description) et par lieu, insensible à la casse. Les offres dont la date limite est passée sont exclues, et la date limite est affichée à l'étudiant |
| EF-06 / RG-03 | Candidature avec lettre, une par offre, au plus 5 actives, uniquement sur une offre publiée de sa filière et jusqu'à la date limite incluse |
| EF-07 | Transitions du tuteur : soumise → en étude → retenue / refusée |
| EF-08 | Acceptation : les autres candidatures actives sont retirées, un poste est attribué, et l'offre passe à « pourvue » quand tous ses postes le sont |
| EF-09 | Retrait possible tant que la candidature est soumise ou en étude |
| EF-10 | Tableau de bord : offres par statut, candidatures (total et par statut), taux de placement |
| RG-01 | `StatutOffre.peutPasserA` ; tout autre passage est refusé |
| RG-02 | `HistoriqueStatut` : objet, auteur, date et heure, ancien et nouveau statut, commentaire. Affiché sur chaque offre et chaque candidature |
| ENF-01 | Voir « Architecture » |
| ENF-02 | 113 tests, contrôle JaCoCo ≥ 60 %, propriétés Sonar dans le `pom.xml` |
| ENF-03 | `./mvnw spring-boot:run` (données de démonstration incluses) |
| ENF-04 | `lang="fr"`, lien d'évitement, focus visible, étiquette sur chaque champ, tableaux avec en-têtes, aucun JavaScript |

## Choix d'interprétation (points ambigus du besoin)

Faute de pouvoir interroger le client, nous avons retenu les interprétations suivantes :

1. **Refus d'une offre et RG-01.** RG-01 interdit tout passage hors de
   brouillon → soumise → publiée → pourvue, mais EF-04 prévoit explicitement qu'une offre
   refusée revient en brouillon. Le passage soumise → brouillon, avec un motif, est donc la seule
   exception admise. Le dernier motif reste affiché au tuteur tant que l'offre est en brouillon et
   il est conservé dans l'historique.
2. **Modification d'une offre.** Seules les offres en brouillon sont modifiables, y compris après
   un refus. Une offre soumise, publiée ou pourvue ne l'est plus.
3. **Offres d'une entreprise.** Tout tuteur de l'entreprise peut consulter, modifier et soumettre
   les offres de son entreprise et traiter les candidatures reçues, même s'il n'a pas créé l'offre
   (EF-02 : « les offres de son entreprise »).
4. **Visibilité pour le responsable.** Le responsable voit toutes les offres qui ciblent sa
   filière, y compris les brouillons, en lecture seule. Il ne voit pas le détail des candidatures
   (lettres de motivation), seulement leur nombre dans le tableau de bord.
5. **Candidature active.** Une candidature est active lorsqu'elle est soumise, en étude ou retenue.
   Les candidatures refusées, retirées ou acceptées ne comptent pas dans la limite de 5.
6. **Une seule candidature par offre.** La règle vaut aussi après un retrait : l'étudiant ne peut
   pas candidater de nouveau à la même offre. Une contrainte d'unicité en base la garantit
   également.
7. **Après acceptation d'un stage.** Un étudiant qui a accepté un stage ne peut plus candidater ni
   accepter un autre stage, puisque l'acceptation retire ses autres candidatures actives (EF-08).
8. **Retrait d'une candidature.** L'étudiant peut retirer sa candidature tant qu'elle est soumise
   ou en étude. Le retrait automatique prévu par EF-08 s'applique aussi aux candidatures retenues.
9. **Offre devenue pourvue.** Quand le dernier poste est attribué, les candidatures encore actives
   sur cette offre passent automatiquement à « refusée » (commentaire « offre pourvue »). Sinon,
   elles resteraient bloquées et occuperaient inutilement le quota de 5 candidatures actives des
   étudiants.
10. **Retenir plusieurs candidats.** Le tuteur peut retenir plus de candidats qu'il n'y a de postes.
    Les postes sont attribués dans l'ordre des acceptations, et l'acceptation est refusée s'il ne
    reste aucun poste.
11. **Traitement par le tuteur.** Les transitions manuelles sont strictement celles d'EF-07 :
    soumise → en étude, puis en étude → retenue ou refusée. Une candidature ne peut plus évoluer
    lorsque l'offre n'est plus publiée.
12. **Historique (RG-02).** La création d'une offre ou d'une candidature est aussi historisée,
    avec un ancien statut vide. Pour les changements automatiques (retraits, offre pourvue, refus
    automatiques), le « qui » est l'utilisateur dont l'action les a déclenchés, et un commentaire
    précise qu'il s'agit d'un changement automatique.
13. **Consultation d'une offre par l'étudiant.** L'étudiant voit les offres publiées de sa
    filière. Il peut aussi revoir une offre de sa filière à laquelle il a candidaté, même si elle
    est devenue pourvue.
14. **Taux de placement (EF-10).** Il se calcule ainsi : nombre d'étudiants de la filière ayant une
    candidature acceptée, divisé par le nombre d'étudiants de la filière, exprimé en pourcentage
    avec une décimale. Il vaut 0 % si la filière n'a aucun étudiant. Les candidatures comptées sont
    celles qui portent sur les offres ciblant la filière.
15. **Bornes de saisie** (le besoin n'en fixe pas) : titre de 150 caractères au plus, description
    de 5 000 au plus, lieu de 120 au plus, durée de 1 à 52 semaines, de 1 à 50 postes, lettre de
    motivation et motif de refus obligatoires (5 000 et 1 000 caractères au plus).
16. **Identifiants et mots de passe des comptes de démonstration.** Ils figurent dans ce README
    parce que l'énoncé le demande. Ce sont des comptes fictifs, réservés à la démonstration. Le
    code ne contient que l'empreinte BCrypt. La gestion des comptes est hors périmètre (section 7).
17. **Concurrence.** Les offres et les candidatures sont versionnées (verrouillage optimiste).
    Si deux étudiants acceptent en même temps le dernier poste, l'un des deux reçoit un message
    lui demandant de réessayer.
18. **Date limite de candidature** (changement C-01) :
    - c'est une date sans heure, **incluse** : on peut candidater jusqu'à 23 h 59 le jour même, selon
      l'horloge du serveur ;
    - elle est **facultative sur un brouillon** (le tuteur peut l'enregistrer plus tard) et
      **obligatoire à la soumission**. Une date déjà passée est refusée à la soumission, mais pas à
      l'enregistrement du brouillon. Le jour même est accepté ;
    - le responsable **ne peut pas publier** une offre soumise dont la date limite est passée
      entre-temps : publier une offre que les étudiants ne verraient jamais n'aurait pas de sens.
      Il la refuse avec un motif, et le tuteur reporte la date avant de la soumettre de nouveau ;
    - une fois la date passée, l'offre publiée reste « publiée » (RG-01 ne prévoit aucun autre statut).
      Elle disparaît simplement de la liste et de la recherche des étudiants, et les nouvelles
      candidatures sont refusées. L'étudiant qui y avait déjà candidaté peut toujours revoir l'offre
      (comme pour une offre pourvue). Le traitement par le tuteur (EF-07), l'acceptation (EF-08) et le
      retrait (EF-09) des candidatures déjà déposées ne changent pas ;
    - le tuteur et le responsable voient la date limite dans leurs listes et sur la fiche de l'offre,
      avec la mention « Date limite passée » lorsqu'elle l'est. Le tableau de bord (EF-10) est inchangé ;
    - les offres d'une base PostgreSQL existante, créées avant ce changement, n'ont pas de date limite.
      Elles restent visibles comme avant et devront en recevoir une si elles repassent par la soumission ;
    - pour que l'offre de démonstration close ait reçu sa candidature de façon régulière, les
      données de démonstration rejouent sa création, sa publication et la candidature avec les
      services métier réglés sur une horloge reculée de 30 jours. Son historique porte donc ces dates.
19. **Hors périmètre** (section 7) : conventions, signatures, rapports, notifications et e-mails,
    import de fichiers et administration des comptes ne sont pas implémentés.
