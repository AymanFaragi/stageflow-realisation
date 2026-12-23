# StageFlow Lite

Application web qui centralise les offres de stage d'un établissement : un tuteur publie une offre, le responsable
de filière la valide, un étudiant candidate puis accepte un stage, et le responsable suit le placement de sa filière.

Le besoin du client est dans `besoin.md`. Les choix de l'équipe sont dans `projet.md` (stack, conventions,
décisions `D-xx`), `specification.md` (user stories et critères), `donnees.md` (entités et données de démonstration)
et `architecture.md` (couches et sécurité). Le journal des validations est `validations.md`, les sprints sont dans
`sprints/`.

## Contenu du dépôt

La branche principale contient l'approche B (la méthode), avec son code à la racine, et les éléments communs.

| Élément | Où |
|---|---|
| Approche B | racine, `sprints/`, `.claude/skills/etape/` ; version livrée : tag `methode/v1.0` |
| Approche A, deux exécutions du prompt unique | tags `oneshot/run-AF` (A1) et `oneshot/run-AQ` (A2) |
| Consignes, conversations et fiches de A | `experience-a/` |
| Cahier de recette et ses résultats | `recette.md` ; gelé aux tags `recette/v1` et `recette/v1.1` |
| Demande de changement | `changement.md` ; dans B : US-09 ; dans A : branches `changement/A1` et `changement/A2` |
| Mesures et comparaison | `comparaison/` |
| Journal | `AI_LOG.md` |

Pour lancer A1 ou A2 : `git checkout oneshot/run-AF` ou `git checkout oneshot/run-AQ`, puis `./mvnw spring-boot:run`.

## Prérequis

| Outil | Pour quoi faire |
|---|---|
| JDK 21, désigné par la variable `JAVA_HOME` | Tout. Le wrapper Maven utilise `JAVA_HOME`, pas le `java` du `PATH`. |
| Microsoft Edge | Seulement les tests de bout en bout, compris dans `verify` |
| Un serveur SonarQube et un jeton | Seulement l'analyse |

Maven n'est pas à installer : le wrapper `mvnw` le télécharge. La base H2 est en mémoire, sans installation.

## Lancer l'application

```sh
./mvnw spring-boot:run
```

Sous PowerShell, écrire `.\mvnw.cmd spring-boot:run`. L'application répond sur <http://localhost:8080>.

Les données de démonstration, toutes fictives, sont recréées à chaque démarrage : rien n'est conservé d'un lancement
à l'autre.

## Accès de démonstration

Tous les comptes partagent un même mot de passe, tiré au hasard à chaque démarrage et affiché dans la console avec
la liste des identifiants. Pour le fixer, définir la variable `STAGEFLOW_DEMO_PASSWORD` avant le lancement : la
console indique alors seulement qu'il est fixé par cette variable. Aucun mot de passe n'est écrit dans le dépôt.

| Identifiant | Rôle | Rattachement |
|---|---|---|
| `lina.morel` | Étudiant | Informatique |
| `hugo.bernard` | Étudiant | Informatique |
| `ines.caron` | Étudiant | Informatique |
| `noe.lambert` | Étudiant | Informatique |
| `sacha.petit` | Étudiant | Gestion |
| `paul.garnier` | Tuteur | Novatek |
| `nadia.leroux` | Tuteur | Novatek |
| `marc.dubreuil` | Tuteur | Alizé Conseil |
| `claire.fontaine` | Responsable de filière | Informatique |
| `yves.marchand` | Responsable de filière | Gestion |

Les offres et candidatures de démonstration sont décrites dans `donnees.md` § 6.

## Tests

```sh
./mvnw clean verify
```

Cette commande lance les tests unitaires (`*Test`), d'intégration (`*IT`), de bout en bout au clavier (`*E2E`, avec
Edge) et les règles d'architecture (ArchUnit). Elle échoue si moins de 60 % des lignes des paquets `domaine` et
`application` sont couvertes. Le rapport de couverture est ensuite dans `target/site/jacoco/index.html`.

## Analyse SonarQube

Définir `SONAR_HOST_URL` et `SONAR_TOKEN` dans l'environnement, jamais dans un fichier, puis :

```sh
./mvnw clean verify sonar:sonar "-Dsonar.projectVersion=v1.0"
```

La commande attend la quality gate du projet `stageflow-methode-c` et échoue si elle n'est pas passée.

## Intégration continue

`.github/workflows/verification.yml` lance `./mvnw -B verify` à chaque push, avec le JDK 21, sans SonarQube et sans
secret.

## Limites connues

- L'intégration continue n'a jamais tourné : le dépôt n'a pas encore été publié. La présence d'Edge sur la machine de
  GitHub, nécessaire aux tests de bout en bout, n'est pas vérifiée.
- Deux décisions attendent la confirmation du client : le refus automatique des candidatures actives quand une offre
  devient pourvue (D-08) et le choix de la quality gate `Sonar way` (D-18).
- Le support gratuit de Spring Boot 3.5 a pris fin le 30 juin 2026 ; le client impose Spring Boot 3.
- La recherche d'offres se fait en mémoire (D-33) : elle est à revoir au-delà de quelques milliers d'offres par
  filière.
- Le focus visible au clavier est vérifié automatiquement sur les parcours P1 et P2 seulement ; les autres écrans
  n'ont pas été regardés dans un navigateur.
- Quatre problèmes SonarQube ont été marqués à la main (S6437 et S2699 en faux positif, deux S3577 acceptés). Ils
  peuvent revenir si les fichiers concernés changent beaucoup.
- La version Maven du `pom.xml` reste `1.0.0-SNAPSHOT`, alors que la livraison est étiquetée `methode/v1.0`.

Le détail des contrôles de livraison est dans `sprints/cloture/bilan.md`.
