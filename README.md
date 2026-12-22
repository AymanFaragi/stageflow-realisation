# StageFlow Lite

Application web de publication des offres de stage et de suivi des candidatures, jusqu'à
l'attribution des postes. Elle répond à l'expression du besoin [`besoin.md`](besoin.md).

- **Étudiant** : consulte et recherche les offres publiées de sa filière dont la date limite de
  candidature n'est pas passée, candidate (jusqu'à la date limite incluse), retire une candidature,
  accepte un stage.
- **Tuteur entreprise** : crée, modifie et soumet les offres de son entreprise (avec leur date
  limite de candidature), traite les candidatures reçues.
- **Responsable de filière** : publie ou refuse (avec motif) les offres de sa filière, consulte le
  tableau de bord (offres par statut, candidatures, taux de placement).

## Stack technique

Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, Thymeleaf (rendu côté serveur),
H2 en mémoire (PostgreSQL facultatif). Tests : JUnit 5, Mockito, MockMvc, HtmlUnit, JaCoCo.

## Lancer l'application

Prérequis : un JDK 21 (`java -version`). Maven n'a pas besoin d'être installé : le dépôt contient
le Maven Wrapper.

```bash
# Linux / macOS / Git Bash
./mvnw spring-boot:run

# Windows (invite de commandes ou PowerShell)
mvnw.cmd spring-boot:run
```

Ouvrir ensuite <http://localhost:8080>. La base H2 est créée en mémoire à chaque démarrage et
remplie automatiquement avec les données de démonstration fictives (ENF-03). Pour changer de port :
`./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=9090`.

Alternative : `./mvnw package -DskipTests` puis `java -jar target/stageflow-lite-1.0.0.jar`.

## Comptes de démonstration

Toutes les données sont fictives. **Mot de passe commun à tous les comptes : `Demo2026!`**

| Identifiant       | Rôle                   | Rattachement                                      | Nom             |
|-------------------|------------------------|---------------------------------------------------|-----------------|
| `etu.alice`       | Étudiant               | Informatique                                      | Alice Martin    |
| `etu.bruno`       | Étudiant               | Informatique                                      | Bruno Petit     |
| `etu.chloe`       | Étudiant               | Informatique                                      | Chloé Garnier   |
| `etu.dylan`       | Étudiant               | Informatique                                      | Dylan Moreau    |
| `etu.emma`        | Étudiant               | Gestion des entreprises et des administrations    | Emma Lambert    |
| `etu.farid`       | Étudiant               | Gestion des entreprises et des administrations    | Farid Benali    |
| `tuteur.nebula`   | Tuteur entreprise      | Nébula Logiciels                                  | Hugo Marchal    |
| `tuteur.comptoir` | Tuteur entreprise      | Comptoir Numérique Durand                         | Inès Rolland    |
| `resp.info`       | Responsable de filière | Informatique                                      | Claire Fontaine |
| `resp.gea`        | Responsable de filière | Gestion des entreprises et des administrations    | Marc Leroux     |

Situation de départ (créée via les services métier, l'historique est donc cohérent). Les dates
limites sont calculées à partir du jour du démarrage (J) :

| Offre                               | Entreprise    | Filière | Statut    | Date limite | Candidatures                                     |
|-------------------------------------|---------------|---------|-----------|-------------|--------------------------------------------------|
| Développeur Java / Spring (2 postes)| Nébula        | INFO    | Publiée   | J + 30      | Alice (soumise), Bruno (retenue), Chloé (retirée) |
| Analyste de données junior          | Comptoir      | INFO    | Publiée   | J + 21      | Alice (en étude), Dylan (refusée)                |
| **Intégrateur web accessible**      | Nébula        | INFO    | Publiée   | **J − 10 (passée)** | Alice (soumise, toujours active)        |
| Support informatique utilisateurs   | Comptoir      | INFO    | Pourvue   | J + 14      | Chloé (acceptée)                                 |
| Administrateur systèmes Linux       | Nébula        | INFO    | Soumise   | J + 45      | —                                                |
| Application mobile de réservation   | Nébula        | INFO    | Brouillon | J + 60      | —                                                |
| Assistant comptable (2 postes)      | Comptoir      | GEA     | Publiée   | J + 30      | Emma (soumise)                                   |
| Assistant contrôle de gestion       | Nébula        | GEA     | Soumise   | J + 40      | —                                                |
| Chargé de communication             | Comptoir      | GEA     | Brouillon (refusée avec motif) | J + 50 | —                                 |

L'offre « Intégrateur web accessible » a été créée, soumise, publiée et a reçu la candidature
d'Alice il y a 40 jours, quand sa date limite était encore à venir (voir l'interprétation 20) : elle
n'apparaît plus aux étudiants (Alice, connectée, ne la voit plus dans les offres mais retrouve sa
candidature dans « Mes candidatures »), alors que `tuteur.nebula` et `resp.info` la voient avec la
mention « (dépassée) » et que la candidature d'Alice peut toujours être traitée.

Taux de placement initial : Informatique 25 % (1/4), GEA 0 %.

## Lancer les tests

```bash
./mvnw verify                      # tous les tests + rapport et contrôle de couverture JaCoCo
./mvnw test -Dgroups=unitaire      # tests unitaires (domaine, services avec Mockito)
./mvnw test -Dgroups=integration   # tests d'intégration (Spring Boot + H2 + MockMvc)
./mvnw test -Dgroups=e2e           # tests de bout en bout (serveur réel + navigateur HtmlUnit)
```

| Type          | Classes                                                                     | Contenu |
|---------------|-----------------------------------------------------------------------------|---------|
| Unitaires     | `domain/*Test`, `service/*ServiceTest`, `ControleAccesTest`                  | Cycles de vie des statuts, règles EF-03 à EF-10, date limite (obligatoire et non passée à la soumission, candidature jusqu'au jour inclus, offre masquée ensuite), contrôles d'accès |
| Intégration   | `SecuriteIntegrationTest`, `PagesIntegrationTest`, `ParcoursMetierIntegrationTest` | Connexion, matrice des droits (403), CSRF, formulaires (dont la date limite), historisation en base, tableau de bord, offre de démonstration à date limite passée |
| Bout en bout  | `e2e/ParcoursCompletE2ETest`                                                 | Parcours complet tuteur → responsable → étudiant → tuteur → étudiant → tableau de bord (avec saisie et affichage de la date limite), offre expirée invisible pour l'étudiant, accès refusés, utilisation au clavier |

Le test E2E utilise HtmlUnit (navigateur Java sans interface) : aucun navigateur ni pilote n'est à
installer.

Rapport de couverture : `target/site/jacoco/index.html`. `./mvnw verify` échoue si la couverture
des lignes ou des branches des paquets métier `fr.stageflow.domain` et `fr.stageflow.service` est
inférieure à 60 % (ENF-02). Couverture constatée : 100 % des lignes du paquet `service`, ~94 % du
paquet `domain`.

### SonarQube

Le `pom.xml` déclare le rapport JaCoCo (`sonar.coverage.jacoco.xmlReportPaths`). Avec le serveur
SonarQube du cours :

```bash
./mvnw verify sonar:sonar -Dsonar.host.url=<url-du-serveur> -Dsonar.token=<jeton>
```

Le jeton est passé en ligne de commande (ou par la variable `SONAR_TOKEN`), jamais stocké dans le
dépôt. Aucun serveur SonarQube n'était disponible pendant le développement : la quality gate n'a pas
pu être exécutée ici. Le code a été écrit en visant ses règles (pas de duplication, constantes pour
les littéraux répétés, pas de code mort, couverture largement au-dessus des seuils usuels).

## PostgreSQL (facultatif)

```bash
export STAGEFLOW_DB_URL=jdbc:postgresql://localhost:5432/stageflow
export STAGEFLOW_DB_USER=stageflow
export STAGEFLOW_DB_PASSWORD=...        # jamais dans le dépôt
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

Les données de démonstration ne sont chargées que si la base ne contient aucun utilisateur.
Pour les désactiver : `--stageflow.demo.enabled=false`.

## Architecture

```
fr.stageflow
├── domain       Entités JPA et règles intrinsèques (cycles de vie StatutOffre / StatutCandidature)
├── repository   Interfaces Spring Data JPA
├── service      Logique métier transactionnelle, contrôle d'accès objet (ControleAcces), historique
├── security     Configuration Spring Security, chargement des comptes, injection de l'utilisateur
├── web          Contrôleurs Thymeleaf par rôle, formulaires validés, gestion des erreurs
└── config       Horloge, données de démonstration
```

## Sécurité (ENF-01)

- Authentification par formulaire (identifiant + mot de passe), mots de passe hachés avec BCrypt.
  Le dépôt ne contient **que l'empreinte BCrypt** du mot de passe de démonstration
  (`application.properties`), aucun mot de passe en clair dans le code de l'application. Le mot de
  passe de démonstration figure dans ce README et dans les tests, car la consigne exige de fournir
  les identifiants des comptes de démonstration ; il ne protège que des données fictives.
- Les droits sont vérifiés **côté serveur à chaque requête**, à deux niveaux :
  1. par URL et par rôle (`/etudiant/**`, `/tuteur/**`, `/responsable/**`) dans `SecurityConfig` ;
  2. par objet dans les services (`ControleAcces`) : entreprise du tuteur, filière du responsable,
     auteur de la candidature. L'utilisateur est relu en base à chaque requête.
  Toute tentative non autorisée renvoie une page « Accès refusé » (HTTP 403).
- Protection CSRF sur tous les formulaires, déconnexion en POST, en-têtes de sécurité
  (Content-Security-Policy, Referrer-Policy…), console H2 désactivée, traces d'erreur masquées.
- Verrouillage optimiste (`@Version`) pour éviter d'attribuer plus de postes que prévu en cas
  d'acceptations simultanées.

## Accessibilité et interface (ENF-04)

Interface entièrement en français (`lang="fr"`), utilisable au clavier : lien d'évitement « Aller
au contenu principal », ordre de tabulation naturel, focus visible très contrasté, toutes les
actions sont des liens ou des boutons de formulaire (aucun JavaScript), chaque champ a une
étiquette, erreurs annoncées (`role="alert"`) et liées aux champs, tableaux avec en-têtes. Le test
E2E vérifie la navigation au clavier (Tab, saisie, Entrée) et la présence des étiquettes.

## Interprétations retenues

Le besoin laisse certains points ouverts ; voici les choix faits (sans pouvoir consulter le client).

1. **Refus d'une offre (RG-01 / EF-04).** RG-01 n'autorise que brouillon → soumise → publiée →
   pourvue, mais EF-04 impose qu'une offre refusée revienne en brouillon. Le passage
   soumise → brouillon est donc l'unique exception, réservée au refus par le responsable (motif
   obligatoire, conservé sur l'offre et dans l'historique, effacé à la soumission suivante).
2. **Modification d'une offre** : seulement en brouillon (une offre soumise ou publiée est figée).
   Tout tuteur de l'entreprise peut gérer les offres de son entreprise.
3. **Candidature active** : soumise, en étude ou retenue. Refusée, retirée et acceptée sont des
   états finaux.
4. **Une seule candidature par offre** : même retirée ou refusée, un étudiant ne peut pas
   recandidater à la même offre (contrainte d'unicité en base).
5. **Étudiant placé** : un étudiant qui a accepté un stage ne peut plus candidater.
6. **Offre pourvue** : lorsqu'elle devient pourvue, ses candidatures encore actives passent
   automatiquement à « refusée » (historisé, commentaire « offre pourvue »). Un tuteur ne peut
   retenir une candidature que si l'offre est encore publiée ; un étudiant ne peut accepter que
   s'il reste un poste.
7. **Changements automatiques (EF-08)** : le retrait des autres candidatures et le passage de
   l'offre à « pourvue » sont historisés avec pour auteur l'étudiant dont l'acceptation les a
   déclenchés, et un commentaire explicatif.
8. **Historique (RG-02)** : la création d'une offre ou d'une candidature est aussi tracée (ancien
   statut vide). L'historique est affiché sur les pages de détail.
9. **Visibilité** : le responsable voit toutes les offres de sa filière, y compris les brouillons
   (lecture seule), mais pas le contenu des candidatures (seulement les compteurs du tableau de
   bord). Un étudiant ne voit que les offres *publiées* de sa filière ; ses candidatures restent
   consultables ensuite même si l'offre est pourvue.
10. **Tableau de bord (EF-10)** : offres de la filière par statut, candidatures reçues par les
    offres de la filière (total et par statut), taux de placement = étudiants de la filière ayant
    une candidature acceptée / étudiants de la filière (0 % si la filière n'a aucun étudiant).
11. **Recherche (EF-05)** : mot-clé cherché dans le titre et la description, lieu par
    correspondance partielle ; insensible à la casse ; critères combinables et facultatifs.
12. **Bornes de saisie** : durée de 1 à 52 semaines, 1 à 50 postes, lettre de motivation de
    5 000 caractères maximum.
13. **Démarrage en une commande (ENF-03)** : `./mvnw spring-boot:run` (le JDK 21 est le seul
    prérequis). La base H2 en mémoire repart des données de démonstration à chaque démarrage.

### Date limite de candidature (changement C-01)

14. **Saisie** : la date limite est un jour (sans heure), saisi par le tuteur dans le formulaire de
    l'offre. Elle est **facultative pour enregistrer un brouillon** (comme un brouillon peut être
    incomplet vis-à-vis de la soumission) mais **obligatoire pour soumettre** l'offre. À la
    soumission (y compris une nouvelle soumission après refus), elle doit être égale ou postérieure
    au jour courant ; sinon la soumission est refusée avec un message et l'offre reste en brouillon.
    Comme le reste de l'offre, elle n'est modifiable qu'en brouillon.
15. **Jour courant** : date de l'horloge du serveur (fuseau du serveur). « Jusqu'à la date limite
    incluse » signifie que l'on peut candidater jusqu'à 23 h 59 le jour de la date limite ; l'offre
    est « dépassée » à partir du lendemain.
16. **Publication** : un responsable ne peut pas publier une offre soumise dont la date limite est
    passée entre-temps (elle serait aussitôt invisible) ; il peut la refuser avec un motif pour que le
    tuteur corrige la date. Cette règle ajoutée est la conséquence la plus cohérente du changement.
17. **Visibilité pour l'étudiant** : une offre dépassée disparaît de la liste et de la recherche
    (EF-05), et sa page de détail lui est refusée (403), comme pour une offre pourvue. Ses
    candidatures sur cette offre restent consultables dans « Mes candidatures », où la date limite
    est affichée avec la mention « (dépassée) ». Une tentative de candidature sur une offre dépassée
    (par exemple formulaire ouvert avant minuit) est refusée et l'étudiant est renvoyé à la liste
    des offres avec le message d'erreur.
18. **Candidatures déjà déposées** : la date limite ne concerne que les *nouvelles* candidatures.
    Passage en étude, retenue, refus, retrait, acceptation (et passage de l'offre à « pourvue »)
    fonctionnent comme avant, même après la date limite. Une offre dépassée reste « publiée » : la
    date limite n'ajoute pas de statut et ne change pas le tableau de bord (EF-10).
19. **Tuteur et responsable** : la date limite est affichée dans leurs listes d'offres et sur le
    détail de l'offre, avec la mention « (dépassée) » une fois passée. Elle est aussi affichée à
    l'étudiant dans la liste des offres (« Candidature jusqu'au … inclus ») et sur l'offre.
20. **Données de démonstration** : toutes les offres ont une date limite relative au jour du
    démarrage, pour que la démonstration reste valable quelle que soit la date. L'offre à date
    limite passée est créée via les services métier avec une horloge reculée de 40 jours, ce qui
    respecte la règle de soumission et date l'historique de façon cohérente.
21. **Offres sans date limite** : seules des offres créées avant ce changement dans une base
    PostgreSQL existante (`ddl-auto=update`, colonne `date_limite` ajoutée vide) peuvent en être
    dépourvues. Elles sont traitées comme sans échéance (toujours visibles si publiées) et affichées
    « Non renseignée » ; un brouillon sans date ne peut pas être soumis.

## Dépannage

Sur certains postes Windows (antivirus ou proxy qui inspecte le HTTPS), Maven échoue au premier
téléchargement des dépendances avec `PKIX path building failed`. Il suffit de faire utiliser à Java
le magasin de certificats Windows :

```powershell
$env:MAVEN_OPTS="-Djavax.net.ssl.trustStoreType=Windows-ROOT"; .\mvnw.cmd spring-boot:run
```
