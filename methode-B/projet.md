# Projet StageFlow Lite

Références : `besoin.md` (EF, RG, ENF). Les décisions `D-xx` du § 6 complètent le besoin sans le remplacer. Les
changements `C-xx` du § 7 le remplacent pour ce qu'ils modifient.

## 1. Stack

| Élément | Version | État |
|---|---|---|
| Java (imposé) | 21 ; JDK utilisé : Microsoft 21.0.13, désigné par `JAVA_HOME` | vérifié |
| Spring Boot (3 imposé) | 3.5.16 | vérifié |
| Spring Security, Spring Data JPA (imposés) | 6.5.11 ; Spring Data 2025.0.13, Hibernate 6.6.53 | gérés par Boot |
| Thymeleaf, rendu côté serveur (imposé) | 3.1.5 | géré par Boot |
| H2 (imposé en développement) | 2.3.232, en mémoire | géré par Boot |
| JUnit, Mockito, AssertJ | 5.12.2, 5.17.0, 3.27.7 | gérés par Boot |
| ArchUnit | 1.5.1 | vérifié |
| Playwright Java (bout en bout) | 1.66.0, avec l'Edge installé | vérifié |
| JaCoCo | 0.8.16 | vérifié |
| Maven | 3.9.9 ; wrapper créé par le plugin 3.3.4 | vérifié |
| Plugin Sonar, serveur SonarQube | 5.9.0.7382, 10.6.0 ; projet `stageflow-methode-c` | vérifié |

« Vérifié » : essayé le 2026-12-16, dans un projet jetable ou dans US-01. Les versions gérées par Boot ne sont
pas répétées dans le `pom.xml`. Playwright y est depuis US-03, avec le premier test de bout en bout.

- Le `java` du PATH de ce poste est un JDK 25 : seul `JAVA_HOME` garantit l'emploi du JDK 21.
- **Risque accepté :** le support gratuit de Spring Boot 3.5 a pris fin le 30 juin 2026. Le client impose
  la version 3 ; les failles découvertes depuis peuvent rester sans correctif gratuit.
- PostgreSQL, facultatif, n'est pas retenu.

## 2. Assistant

Claude Code 2.1.350, modèle Claude Opus 5.5 (`claude-opus-5-5`). Tout changement est noté ici.

## 3. Conventions

- **Langue :** métier, interface et messages en français. Code en français sans accents, avec les suffixes
  techniques en anglais (`OffreService`, `OffreRepository`).
- **Nommage :** classes en `PascalCase`, méthodes et variables en `camelCase`, constantes en
  `MAJUSCULES`, tables et colonnes en `snake_case`.
- **Format :** UTF-8, fins de ligne LF, 4 espaces en Java, 2 en HTML, lignes de 120 caractères au plus.
- **Messages d'erreur :** ils disent quoi corriger, près du champ concerné, sans détail technique.
- **Interface (ENF-04) :** toute action est faisable au clavier, avec un focus visible et un libellé par champ.
- **Sécurité (ENF-01) :** droits vérifiés côté serveur à chaque requête ; mots de passe stockés hachés ;
  aucun mot de passe ni secret dans le dépôt ; données fictives seulement.
- **Tests :** `*Test` (unitaire), `*IT` (intégration), `*E2E` (bout en bout). Chaque test cite son critère.
- **Git :** message court à l'impératif, en anglais, préfixé `[agent]` ou `[manuel]` ; un commit après
  chaque `ACCEPTÉ` ; ni `push` par l'agent, ni réécriture de l'historique.

## 4. Commandes

Toutes ont été essayées dans US-01. Sous PowerShell, écrire `.\mvnw.cmd` au lieu de `./mvnw` et garder les
guillemets de la dernière commande.

| Action | Commande |
|---|---|
| Lancer, avec les données de démonstration (ENF-03) | `./mvnw spring-boot:run` |
| Lancer tous les tests | `./mvnw clean verify` |
| Mesurer la couverture | `./mvnw clean verify`, puis ouvrir `target/site/jacoco/index.html` |
| Analyser | `./mvnw clean verify sonar:sonar "-Dsonar.projectVersion=US-xx"` |

L'application répond sur `http://localhost:8080` ; ses comptes et leur mot de passe sont affichés dans la console.
L'analyse lit l'adresse et le jeton dans `SONAR_HOST_URL` et `SONAR_TOKEN`, jamais dans un fichier. Elle attend la
quality gate et échoue si celle-ci n'est pas passée.

## 5. Définition de « terminé »

Une story est terminée quand :

1. les plans sont `VALIDÉ` et la story complète est `ACCEPTÉ` dans `validations.md` ;
2. chaque critère d'acceptation est couvert par au moins un test ;
3. tous les tests et la règle ArchUnit réussissent, sans test désactivé ;
4. la couverture de la logique métier est d'au moins 60 % des lignes (ENF-02, D-19) ;
5. la quality gate SonarQube (D-18) est passée sur le nouveau code.

Aucune exception n'est prévue d'avance.

## 6. Décisions

**Origine de toutes les décisions : interprétation du binôme**, validée le 2026-12-16. Aucune réponse du
client n'a été reçue. Une réponse contraire du client l'emporte et modifie la ligne concernée.

| N° | Réf. | Décision |
|---|---|---|
| D-01 | EF-04, RG-01 | **Contradiction du besoin.** Le passage soumise → brouillon est permis, uniquement par un refus motivé du responsable. |
| D-02 | EF-03 | Une offre n'est modifiable qu'en brouillon. |
| D-03 | RG-01 | Une offre ne peut être ni supprimée, ni dépubliée, ni close. |
| D-04 | EF-06 | Une candidature est active si elle est soumise, en étude ou retenue. Acceptée, refusée et retirée sont des statuts finaux. |
| D-05 | EF-06 | On ne recandidate jamais à la même offre, même après un retrait ou un refus. |
| D-06 | EF-08 | Après une acceptation, l'étudiant ne peut ni candidater ailleurs ni se dédire. |
| D-07 | EF-08, EF-09 | Le retrait automatique touche toutes les autres candidatures actives, y compris retenues. EF-09 ne limite que le retrait manuel. |
| D-08 | EF-07, EF-08 | **Ajout au besoin, à confirmer par le client.** Quand une offre devient pourvue, ses candidatures encore actives sont refusées automatiquement, quel que soit leur statut. |
| D-09 | EF-07 | Un tuteur peut retenir plus de candidats que de postes ; les premiers à accepter l'emportent. |
| D-10 | EF-07 | Un tuteur ne retient ou ne refuse qu'une candidature en étude. |
| D-11 | EF-02 | Un tuteur gère toutes les offres de son entreprise, y compris celles de ses collègues. |
| D-12 | EF-02, EF-10 | Le responsable lit les offres de sa filière dès leur soumission. Il ne connaît les brouillons et les candidatures que par leur nombre. |
| D-13 | EF-05 | L'étudiant ne voit une offre pourvue que s'il y a candidaté. |
| D-14 | RG-02 | L'auteur d'un changement automatique est l'utilisateur qui l'a déclenché, avec la mention « automatique ». L'historique suit les droits de l'objet ; un étudiant n'y voit jamais le nom d'un autre étudiant. |
| D-15 | EF-02, ENF-01 | Accès interdit : 403. Objet inexistant : 404. Utilisateur anonyme : page de connexion. |
| D-16 | EF-06, EF-08 | Si deux actions simultanées sont incompatibles (dernier poste, 6e candidature active, doublon), une seule réussit. La base le garantit et l'autre utilisateur reçoit un message clair. |
| D-17 | EF-01, ENF-01, ENF-03 | Un mot de passe de démonstration aléatoire est créé à chaque démarrage et affiché dans la console avec les identifiants. `STAGEFLOW_DEMO_PASSWORD`, facultative, permet de le fixer. |
| D-18 | ENF-02 | **À confirmer par l'enseignant.** La quality gate du cours est `Sonar way`. Sur le nouveau code : 0 problème, couverture ≥ 80 %, duplication ≤ 3 %, 100 % des points de sécurité revus. |
| D-19 | ENF-02 | Les 60 % se mesurent en lignes, sur les classes métier. `architecture.md` fixe les paquets concernés. |
| D-20 | EF-10 | Le tableau de bord compte toutes les candidatures, quel que soit leur statut. Le taux de placement a une décimale, ou « – » si la filière n'a aucun étudiant. |
| D-21 | EF-05 | La recherche porte sur un texte partiel, sans tenir compte de la casse ni des accents : mot-clé dans le titre ou la description, et lieu. Les deux critères se cumulent. |
| D-22 | EF-03, EF-06 | Tous les champs sont obligatoires. Durée : 1 à 52 semaines ; postes : 1 à 50 ; titre : 150 caractères ; lieu : 100 ; description et lettre : 5 000. |
| D-23 | § 6 | H2 est en mémoire : les données de démonstration sont recréées à chaque démarrage. |
| D-24 | EF-02, RG-02 | Quand l'acceptation d'un étudiant rend une offre pourvue, son nom est enregistré. Le tuteur le voit ; le responsable lit « un étudiant (automatique) ». |
| D-25 | EF-04 | Le motif de refus d'une offre est obligatoire, limité à 1 000 caractères et visible par les tuteurs de l'entreprise. |
| D-26 | EF-06, RG-03 | Candidater à une offre pourvue de sa filière est refusé avec un message clair. Pour une offre d'une autre filière, en brouillon ou soumise : 403. |
| D-27 | EF-04, RG-02 | Le motif d'un refus est visible par les tuteurs de l'entreprise et par le responsable de la filière, jamais par un étudiant, même dans l'historique. |
| D-28 | EF-03 | Si deux tuteurs modifient le même brouillon en même temps, le second enregistrement est refusé avec un message demandant de recharger l'offre. |
| D-29 | RG-02 | Les dates de l'historique sont stockées en temps universel et affichées à l'heure de Paris. |
| D-30 | ENF-02 | Une intégration continue GitHub Actions lance `./mvnw verify` à chaque push, sans SonarQube et sans secret. Son fichier est créé dans US-01. |
| D-31 | ENF-02 | Les tests de bout en bout font partie de `./mvnw verify`. Edge est nécessaire pour cette commande, pas pour lancer l'application. |
| D-32 | ENF-02 | `./mvnw verify` échoue si moins de 60 % des lignes de `domaine` et `application`, pris ensemble, sont couvertes. |
| D-33 | EF-05 | La recherche de D-21 se fait en Java, sur les offres que l'étudiant peut voir. Elle est à revoir si une filière dépasse quelques milliers d'offres. |
| D-34 | C-01, EF-03, D-22 | La date limite de candidature n'est obligatoire qu'à la soumission, et elle ne peut alors pas être déjà passée. Un brouillon s'enregistre sans date limite ou avec une date passée. Comme le reste du contenu, elle ne change qu'en brouillon (D-02). |
| D-35 | C-01, EF-04 | **Ajout au besoin, à confirmer par le client.** Le responsable ne peut pas publier une offre soumise dont la date limite est passée : il reçoit un message et peut la refuser avec un motif. |
| D-36 | C-01, EF-05, EF-06 | Une offre publiée dont la date limite est passée est absente de la liste et de la recherche de l'étudiant. Il ne la lit que s'il y a candidaté, sinon 403 (comme D-13). S'il tente de candidater : message (comme D-26). |
| D-37 | C-01, D-29 | La date limite est une date sans heure. Elle est passée quand elle précède la date du jour à l'heure de Paris : on candidate jusqu'à 23 h 59, heure de Paris, le jour de la date limite. |
| D-38 | C-01, EF-02 | Le tuteur et le responsable voient la date limite de l'offre, sans autre mention, que la date soit passée ou non. |

D-34 à D-38 viennent du changement C-01 : interprétation du binôme, validée le 2026-12-17.

## 7. Changements

Un changement est une demande du client postérieure à `besoin.md`. Pour ce qu'il modifie, il remplace le besoin
d'origine ; il est réalisé par une nouvelle story.

| N° | Date | Story | Texte exact de la demande |
|---|---|---|---|
| C-01 | 2026-12-17 | US-09 | Voir ci-dessous. |

**C-01 – Date limite de candidature**, reçu le 2026-12-17 :

> Chaque offre de stage porte désormais une date limite de candidature, saisie par le tuteur avec les autres
> informations de l'offre (EF-03). Elle est obligatoire pour soumettre l'offre, et elle ne peut pas être déjà
> passée au moment de la soumission.
>
> Un étudiant peut candidater jusqu'à la date limite incluse. La date limite est affichée à l'étudiant sur l'offre.
>
> Une fois la date limite passée, l'offre n'apparaît plus parmi les offres que l'étudiant consulte ou recherche
> (EF-05), et toute nouvelle candidature est refusée (EF-06). Les candidatures déjà déposées continuent d'être
> traitées normalement (EF-07 à EF-09). Le tuteur et le responsable voient toujours l'offre, avec sa date limite.
>
> Les offres de démonstration reçoivent une date limite. Au moins une offre publiée de démonstration a une date
> limite déjà passée et a reçu une candidature encore active.
