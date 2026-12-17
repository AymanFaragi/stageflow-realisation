# Clôture – Bilan de livraison

**État :** contrôles faits par l'agent, en attente de l'acceptation du binôme.
**Temps :** début 12:49, fin des contrôles 12:58 le 2026-12-17 (heures relevées par `date`).
**Version contrôlée :** commit `3605355` (fin d'US-08), plus `README.md` et ce bilan.

## 1. Mesures sur la version finale

Commande : `./mvnw clean verify sonar:sonar "-Dsonar.projectVersion=v1.0"`, `BUILD SUCCESS` en 2 min 10 s.

| Mesure | Valeur |
|---|---|
| Tests (lancés / échoués / ignorés) | 391 / 0 / 0 (173 unitaires, 216 d'intégration, 2 de bout en bout) |
| Règles ArchUnit | AR-01 à AR-09, toutes réussies |
| Couverture JaCoCo de `domaine` et `application` | 100 % des lignes (542 sur 542) ; seuil de 60 % respecté |
| Quality gate SonarQube | passée |
| Bugs / vulnérabilités / code smells | 0 / 0 / 0 ; 0 problème ouvert |
| Couverture SonarQube | 100 % sur le nouveau code, 99,4 % au total |
| Duplication / points de sécurité | 0,0 % / 0 |
| Problèmes marqués à la main | S6437 (`SecuriteConfig`) et S2699 (`ParcoursPublicationE2E`) en faux positif ; S3577 sur les deux classes `*E2E` accepté |

Les lignes `ERROR` du journal des tests (index unique, attente de verrou) viennent des tests d'accès simultanés, qui
les provoquent volontairement.

## 2. Couverture du besoin

Les tests cités ont été relevés dans `src/test/java` (classes et `@DisplayName`), pas seulement dans les plans.

| Exigence | Story | Tests qui la prouvent | État réel |
|---|---|---|---|
| EF-01 | US-01 | `AccesIT` (T-01.8 : même message pour mot de passe faux et identifiant inconnu) ; `DonneesDemonstrationIT` (T-01.15 : 10 comptes, 2 filières, 2 entreprises) ; `MotDePasseDemonstrationIT` (T-01.14) | Réussi ; vérifié aussi dans un clone neuf (§ 4) |
| EF-02 | US-01 à US-08 | `AccesIT`, `AccesEntrepriseIT`, `AccesFiliereIT`, `AccesCandidatureIT`, `AccesTraitementIT`, `AccesAcceptationIT`, `AccesRetraitIT`, `AccesTableauDeBordIT` | Réussi ; détail par route au § 3 |
| EF-03 | US-02 | `RedactionOffreIT` (CA-02.1 à CA-02.3), `OffreTest`, `ContenuOffreTest`, `SoumissionSimultaneeIT` (D-28) | Réussi |
| EF-04 | US-03 | `DecisionOffreIT` (CA-03.1 à CA-03.3), `OffreTest`, `ParcoursPublicationE2E` (P1) | Réussi |
| EF-05 | US-01 | `RechercheOffreIT` (CA-01.1, CA-01.2), `RechercheOffreTest`, `OffreServiceTest` | Réussi |
| EF-06 | US-04 | `EnvoiCandidatureIT` (CA-04.1, CA-04.2, dont les envois simultanés), `CandidatureTest`, `ContraintesIT` (I-03) | Réussi |
| EF-07 | US-05 | `TraitementCandidatureIT` (CA-05.1, CA-05.2), `TraitementCandidatureTest`, `TraitementSimultaneIT` | Réussi |
| EF-08 | US-06 | `AcceptationIT` (CA-06.1 à CA-06.3), `AcceptationTest`, `AcceptationSimultaneeIT`, `ParcoursPlacementE2E` (P2) | Réussi |
| EF-09 | US-07 | `RetraitIT` (CA-07.1, CA-07.2), `RetraitTest`, `RetraitSimultaneIT` | Réussi |
| EF-10 | US-08 | `TableauDeBordIT` (CA-08.1, CA-08.2), `TauxDePlacementTest`, `TableauDeBordServiceTest`, `DonneesDemonstrationIT` (T-08.7), P2 étape 5 (T-08.8) | Réussi |
| RG-01 | US-02, US-03, US-06 | `OffreTest` ; `AccesFiliereIT` (T-03.14 : supprimer, dépublier, clore n'existent pas) ; `DecisionOffreIT` (T-03.10) ; règle AR-09 (pas de `setStatut`) | Réussi |
| RG-02 | US-02 à US-07 | `ContraintesIT` (RG-02, I-05) ; vérifications d'historique dans les tests de CA-02.2, CA-03.1, CA-03.2, CA-04.1, CA-05.1, CA-06.1, CA-06.2, CA-07.1 ; `AuteurAfficheTest` (D-14, D-24) | Réussi |
| RG-03 | US-04 | `AccesCandidatureIT` (T-04.10 : brouillon, soumise ou autre filière, 403), `CandidatureTest`, `EnvoiCandidatureIT` (offre pourvue, D-26) | Réussi |
| ENF-01 | toutes | Les 8 classes `Acces*IT` (403, 404, page de connexion, CSRF) ; `DonneesDemonstrationIT` (mots de passe hachés) ; `AccesIT` (le haché ne reste pas en session) ; recherche de secrets (§ 5) | Réussi |
| ENF-02 | toutes | Quality gate et JaCoCo (§ 1) | Réussi, sous réserve de D-18 (gate du cours à confirmer) |
| ENF-03 | US-01 | Essai dans un clone neuf (§ 4) | Réussi |
| ENF-04 | toutes | `PagesErreurIT` (pages 403, 404 et d'erreur en français) ; `ParcoursPublicationE2E` et `ParcoursPlacementE2E` au clavier | Partiel : le focus visible n'a été regardé dans un navigateur que sur P1 et P2 |

## 3. Droits d'accès, route par route

Niveau 1 : `SecuriteConfig` ferme tout aux visiteurs, sauf `/connexion` et `/style.css`. Toute action qui modifie une
donnée est un `POST` avec jeton CSRF. Niveau 2 : rôle porté par `@PreAuthorize` sur chaque méthode publique de
service (AR-07). Niveau 3 : contrôle de la ressource au début de la méthode de service.

| Route | Rôle exigé | Ressource contrôlée | Tests de refus |
|---|---|---|---|
| `GET /connexion`, `POST /connexion` | aucun | – | T-01.8 (identifiants faux) |
| `POST /deconnexion` | connecté | – | T-01.13 (sans CSRF, 403) |
| `GET /` | connecté | – (redirige l'étudiant vers `/offres`) | T-01.9 (anonyme) |
| `GET /offres` | ETUDIANT | offres publiées de sa filière, et pourvues s'il y a candidaté | T-01.9, T-01.12 |
| `GET /offres/{id}` | ETUDIANT | filière, statut, D-13 | T-01.9 à T-01.12, T-04.16 |
| `POST /offres/{id}/candidater` | ETUDIANT | filière et statut (RG-03, D-26) | T-04.10, T-04.12 (anonyme, autre rôle, CSRF, 404) |
| `GET /candidatures` | ETUDIANT | ses candidatures | T-04.11, T-04.12 |
| `GET /candidatures/{id}` | ETUDIANT | auteur de la candidature | T-04.11, T-04.12 |
| `POST /candidatures/{id}/accepter` | ETUDIANT | auteur de la candidature | T-06.13 (autre étudiant, tuteur, responsable, anonyme, CSRF, 404) |
| `POST /candidatures/{id}/retirer` | ETUDIANT | auteur de la candidature | T-07.7 (idem) |
| `GET /entreprise/offres` | TUTEUR | offres de son entreprise | T-02.12 (Marc ne voit pas l'offre de Novatek), T-02.13, T-02.14 |
| `GET /entreprise/offres/nouvelle`, `POST /entreprise/offres` | TUTEUR | entreprise du tuteur | T-02.13, T-02.14 |
| `GET /entreprise/offres/{id}` | TUTEUR | entreprise de l'offre | T-02.12, T-02.14, T-05.10 |
| `GET` et `POST /entreprise/offres/{id}/modifier` | TUTEUR | entreprise de l'offre ; version (D-28) | T-02.12, T-02.14 |
| `POST /entreprise/offres/{id}/soumettre` | TUTEUR | entreprise de l'offre | T-02.12, T-02.14 |
| `GET /entreprise/candidatures/{id}` | TUTEUR | entreprise de l'offre visée | T-05.10, T-05.11 |
| `POST /entreprise/candidatures/{id}/etudier`, `/retenir`, `/refuser` | TUTEUR | entreprise de l'offre visée | T-05.10, T-05.11 (autre tuteur, étudiant, responsable, anonyme, CSRF, 404) |
| `GET /filiere/offres` | RESPONSABLE | sa filière, sans brouillon | T-03.12, T-03.13, T-03.15 (Gestion et brouillon absents) |
| `GET /filiere/offres/{id}` | RESPONSABLE | sa filière, hors brouillon (D-12) | T-03.11, T-03.13 |
| `POST /filiere/offres/{id}/publier`, `/refuser` | RESPONSABLE | sa filière, hors brouillon | T-03.11 à T-03.13 |
| `GET /filieres/{id}/tableau-de-bord` | RESPONSABLE | sa filière | T-08.6 (Lina, Paul, Yves, Claire sur Gestion, anonyme, 404) |

**Constat :** chaque route a un rôle exigé, un contrôle de la ressource quand elle en vise une, et au moins un test de
refus. Aucune route sans test n'a été trouvée.

## 4. Essai sur un poste propre

1. `git clone` du dépôt dans un dossier neuf du scratchpad, au commit `3605355`. Le `README.md`, pas encore commité, y
   a été copié.
2. Port 8080 vérifié libre, puis `./mvnw spring-boot:run` lancé, comme le dit le `README.md`. L'application a démarré en
   4,5 s et la console a affiché les 10 identifiants et le mot de passe.
3. Connexion par HTTP (jeton CSRF, session) avec les 10 comptes, mot de passe lu dans la console sans être affiché :

   | Comptes | Arrivée | Lien principal |
   |---|---|---|
   | 5 étudiants | `/offres`, « Offres de stage » | `/candidatures` |
   | 3 tuteurs | `/`, « Bonjour … » | `/entreprise/offres` |
   | Claire, Yves | `/`, « Bonjour … » | `/filiere/offres`, `/filieres/1` ou `/filieres/2/tableau-de-bord` |

   Un mot de passe faux ramène à la page de connexion.
4. Le processus lancé (PID 22796) a été arrêté, le port 8080 est libéré et seul le clone a été supprimé.

**Limites :** même poste, avec son JDK et son cache Maven. Ce n'est pas une machine vierge. Les écrans n'ont pas été
regardés dans un navigateur.

## 5. Secrets et données

- **Outil prévu :** `gitleaks` n'a pas pu servir. Sur ce poste, c'est un raccourci `rokit` qui n'est rattaché à aucun
  projet. La recherche a donc été faite avec `grep`.
- **Fichiers versionnés :** les motifs `password`, `motdepasse`, `secret`, `token` et `api_key`, suivis d'une valeur
  littérale, donnent 2 occurrences :
  - `src/test/java/fr/stageflow/demonstration/MotDePasseDemonstrationIT.java:50` ;
  - `src/test/java/fr/stageflow/web/PagesErreurIT.java:46`.

  Ce sont des mots de passe de test tirés au hasard à chaque lancement (`JeuDeDonnees.MOT_DE_PASSE`, un UUID), pas
  des secrets.
- **Historique Git** (21 commits, toutes branches) :
  - mêmes 2 occurrences, au même endroit ;
  - aucun jeton SonarQube ou GitHub, aucune clé privée ou AWS ;
  - aucun haché BCrypt ;
  - aucun fichier `.env`, `credentials`, `.pem`, `.key` ni `settings.local`.
- **Données personnelles :** aucune adresse e-mail dans les fichiers ni dans l'historique des contenus. Les personnes
  de démonstration sont celles, fictives, de `donnees.md`. Seules les métadonnées des commits portent l'auteur et son
  adresse, comme tout dépôt Git.

## 6. Cohérence

- **Documents et code :**
  - les 9 règles AR de `architecture.md` sont dans `ArchitectureTest` ;
  - les réglages annoncés sont dans `application.properties` : console H2 désactivée, `ddl-auto=validate`,
    `open-in-view=false` ;
  - les données de démonstration de `donnees.md` § 6 sont vérifiées par `DonneesDemonstrationIT` ;
  - les commandes de `projet.md` § 4 ont été rejouées.

  La vérification des documents est un contrôle par sondage, pas une relecture ligne à ligne.
- **Code mort :**
  - aucune classe de `src/main` n'est inutilisée. Les classes non citées ailleurs sont des composants Spring
    (contrôleurs, configuration, démarrage) ;
  - aucune méthode publique n'apparaît une seule fois.
- **`TODO` / `FIXME` :** aucun.
- **Dépendances :** les 5 starters, H2 et les 4 dépendances de test sont toutes employées.

## 7. Écarts et défauts constatés

Aucun n'a été corrigé ici. Chacun relève, si le binôme le décide, d'une `correction`.

| N° | Constat | Gravité |
|---|---|---|
| E-1 | Les bilans d'US-01 à US-08 regroupent les étapes de sprint en deux arrêts, contrairement au rythme d'`AGENTS.md`. L'écart vient de la décision du binôme du 13/12/2026, notée dans `.claude/skills/etape/etapes/sprint.md`, ligne 11, qui l'assume. | Écart assumé |
| E-2 | `sprints/US-07/bilan.md` et `sprints/US-08/bilan.md` indiquaient encore « en attente de l'acceptation du binôme », alors que `validations.md` les note `ACCEPTÉ`. | Corrigé dans la clôture, sur décision du binôme |
| E-3 | Le `pom.xml` porte la version `1.0.0-SNAPSHOT`, alors que la livraison est étiquetée `methode/v1.0`. | Limite connue, `pom.xml` inchangé (décision du binôme) |
| E-4 | L'intégration continue n'a jamais tourné, et Edge sur la machine de GitHub n'est pas vérifié. | Risque, attend un `push` |
| E-5 | D-08 et D-18 attendent la confirmation du client. | Risque |
| E-6 | ENF-04 : le focus visible n'a pas été regardé dans un navigateur hors P1 et P2. | Vérification partielle |
| E-7 | Le support gratuit de Spring Boot 3.5 est terminé (risque accepté dans `projet.md`). La recherche est faite en Java (D-33). | Limites connues |
| E-8 | `gitleaks`, prévu au plan, n'a pas pu être lancé : la recherche de secrets repose sur des motifs `grep`. | Contrôle moins complet que prévu |
