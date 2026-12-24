# StageFlow Lite

Application web de publication des offres de stage et de suivi des candidatures, jusqu'à
l'attribution des postes. Elle répond à l'expression du besoin [`besoin.md`](besoin.md).

- **Étudiant** : consulte et recherche les offres publiées de sa filière, candidate, retire une
  candidature, accepte un stage.
- **Tuteur entreprise** : crée, modifie et soumet les offres de son entreprise, traite les
  candidatures reçues.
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

Situation de départ (créée via les services métier, l'historique est donc cohérent) :

| Offre                               | Entreprise    | Filière | Statut    | Candidatures                                     |
|-------------------------------------|---------------|---------|-----------|--------------------------------------------------|
| Développeur Java / Spring (2 postes)| Nébula        | INFO    | Publiée   | Alice (soumise), Bruno (retenue), Chloé (retirée) |
| Analyste de données junior          | Comptoir      | INFO    | Publiée   | Alice (en étude), Dylan (refusée)                |
| Support informatique utilisateurs   | Comptoir      | INFO    | Pourvue   | Chloé (acceptée)                                 |
| Administrateur systèmes Linux       | Nébula        | INFO    | Soumise   | —                                                |
| Application mobile de réservation   | Nébula        | INFO    | Brouillon | —                                                |
| Assistant comptable (2 postes)      | Comptoir      | GEA     | Publiée   | Emma (soumise)                                   |
| Assistant contrôle de gestion       | Nébula        | GEA     | Soumise   | —                                                |
| Chargé de communication             | Comptoir      | GEA     | Brouillon (refusée avec motif) | —                           |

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
| Unitaires     | `domain/*Test`, `service/*ServiceTest`, `ControleAccesTest`                  | Cycles de vie des statuts, règles EF-03 à EF-10, contrôles d'accès |
| Intégration   | `SecuriteIntegrationTest`, `PagesIntegrationTest`, `ParcoursMetierIntegrationTest` | Connexion, matrice des droits (403), CSRF, formulaires, historisation en base, tableau de bord |
| Bout en bout  | `e2e/ParcoursCompletE2ETest`                                                 | Parcours complet tuteur → responsable → étudiant → tuteur → étudiant → tableau de bord, accès refusés, utilisation au clavier |

Le test E2E utilise HtmlUnit (navigateur Java sans interface) : aucun navigateur ni pilote n'est à
installer.

Rapport de couverture : `target/site/jacoco/index.html`. `./mvnw verify` échoue si la couverture
des lignes ou des branches des paquets métier `fr.stageflow.domain` et `fr.stageflow.service` est
inférieure à 60 % (ENF-02). Couverture constatée : ~100 % des lignes du paquet `service`, ~94 % du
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

## Dépannage

Sur certains postes Windows (antivirus ou proxy qui inspecte le HTTPS), Maven échoue au premier
téléchargement des dépendances avec `PKIX path building failed`. Il suffit de faire utiliser à Java
le magasin de certificats Windows :

```powershell
$env:MAVEN_OPTS="-Djavax.net.ssl.trustStoreType=Windows-ROOT"; .\mvnw.cmd spring-boot:run
```
