# Architecture de StageFlow Lite

Références : `besoin.md` (EF, RG, ENF), `specification.md` (critères `CA-xx`), `donnees.md` (invariants `I-xx`) et
`projet.md` § 6 (décisions `D-xx`). Les classes citées sont des exemples : chaque sprint ne crée que celles de sa story.

## 1. Couches

Le paquet racine est `fr.stageflow`. Il ne contient que la classe de démarrage.

| Paquet | Rôle et contenu | Interdit |
|---|---|---|
| `web` | Reçoit les requêtes : contrôleurs, formulaires, configuration de sécurité HTTP, gestion des erreurs | Règle de gestion, dépôt, entité JPA |
| `application` | Exécute une action : services, droits, transactions, verrous, préparation des données à afficher | HTTP, HTML |
| `domaine` | Décide : entités, statuts, règles de gestion, limites de saisie, recherche, calcul du taux | Spring, lecture ou écriture en base |
| `persistance` | Lit et écrit : interfaces Spring Data, requêtes, verrous | Règle de gestion |
| `demonstration` | Crée les données fictives au démarrage | Être utilisé par un autre paquet |

Les vues Thymeleaf sont dans `src/main/resources/templates`. Elles affichent ce qu'elles reçoivent, sans rien décider :
le service indique par exemple si le bouton « Accepter » est utile.

```mermaid
flowchart LR
    web --> application
    web -->|hors entités| domaine
    application --> domaine
    application --> persistance
    persistance --> domaine
    demonstration --> domaine
    demonstration --> persistance
```

**Choix retenus**

- **Noms :** paquets et classes en français sans accents, suffixes techniques en anglais (`OffreController`,
  `OffreForm`, `OffreService`, `OffreRepository`).
- **Annotations JPA :** sur les classes de `domaine`, pour ne pas maintenir deux modèles.
- **Dépôts :** interfaces Spring Data dans `persistance`, sans interface supplémentaire.
- **Données affichées :** un service renvoie des `record` de `application`, jamais une entité. La session Hibernate
  est fermée avant l'affichage (`spring.jpa.open-in-view=false`).
- **Tables :** créées par `src/main/resources/schema.sql`, qui contient les contraintes I-01 à I-05 et I-13.
  Hibernate vérifie que les entités y correspondent (`spring.jpa.hibernate.ddl-auto=validate`) et ne modifie rien.

## 2. Règles de dépendance

Chaque règle devient un test ArchUnit dans US-01.

| N° | Règle |
|---|---|
| AR-01 | `web` ne dépend ni de `persistance`, ni d'une classe annotée `@Entity` |
| AR-02 | `application` ne dépend ni de `web`, ni de `jakarta.servlet`, `org.springframework.web` ou `org.springframework.http` |
| AR-03 | `domaine` ne dépend d'aucun autre paquet de `fr.stageflow`, ni de `org.springframework` |
| AR-04 | Dans `fr.stageflow`, `persistance` ne dépend que de `domaine` |
| AR-05 | Aucun paquet ne dépend de `demonstration`, qui ne dépend lui-même que de `domaine` et `persistance` |
| AR-06 | Il n'y a aucun cycle entre les paquets de `fr.stageflow` |
| AR-07 | Toute méthode publique d'une classe `@Service` porte `@PreAuthorize`, sauf celle qui charge le compte à la connexion |
| AR-08 | `@Transactional` n'apparaît que dans `application` et `demonstration` |
| AR-09 | Aucune classe de `domaine` n'a de méthode `setStatut` |

## 3. Qui applique quelle règle

Une règle a une seule couche responsable. Les autres peuvent l'aider, sans la redéfinir.

| Règle | Responsable | Aide des autres couches |
|---|---|---|
| EF-01, D-17 : connexion ; mot de passe de démonstration | `web` ; `demonstration` | `application` charge le compte |
| EF-02, D-11, D-12, D-13 : qui accède à quoi | `application` | `persistance` ne lit que les lignes utiles |
| D-14, D-24, D-27 : noms et motifs masqués | `application` | – |
| RG-01, D-01 à D-03, D-10, EF-09 : passages de statut permis | `domaine` | – |
| RG-02 : historique | `domaine` | `application` fournit l'auteur et la date |
| RG-03, D-26 : offre ouverte à une candidature | `domaine` | `application` choisit 403 ou message |
| EF-06, D-04 à D-06 : 5 actives, une par offre, aucun stage accepté | `domaine` | `application` verrouille et fournit les nombres ; la base refuse un doublon |
| EF-08, D-07 à D-09 : acceptation et effets automatiques | `domaine` | `application` verrouille et fournit les candidatures |
| D-16 : actions simultanées | `application` | `persistance` pose les verrous |
| D-21, D-33 : recherche | `domaine` | `application` fournit les offres visibles |
| D-22, D-25 : champs obligatoires et limites | `domaine` | `web` affiche le message sur le champ ; la base a les mêmes limites |
| D-28 : modification concurrente d'un brouillon | `application` | `web` renvoie la version lue |
| D-20 : indicateurs | `domaine` (taux) | `persistance` compte ; `web` met en forme |
| D-29 : heure de Paris | `web` | `domaine` conserve un instant |
| C-01, D-34 à D-37 : date limite de candidature | `domaine` | `application` fournit l'instant de l'action, lu dans une horloge, et choisit 403 ou message ; `domaine` en déduit la date du jour à l'heure de Paris ; la base exige une date limite hors brouillon (I-13) |

Pour RG-02, l'action métier de l'entité (`soumettre`, `publier`, `accepter`…) change le statut **et** ajoute la ligne
d'historique. Aucun autre moyen de changer un statut n'existe (AR-09).

## 4. Sécurité

**Authentification**
- Formulaire de connexion Spring Security et session. Un identifiant inconnu et un mot de passe faux donnent le même
  message.
- Mots de passe hachés avec BCrypt.
- Protection CSRF active. Toute action qui modifie une donnée est un `POST`, déconnexion comprise.
- La console web de H2 est désactivée.
- La session garde l'`id`, le rôle et le rattachement de l'utilisateur, dans un objet `UtilisateurConnecte` que le
  contrôleur transmet au service.

**Droits, vérifiés sur le serveur à chaque requête**

| Niveau | Question | Où |
|---|---|---|
| 1. Connexion | La personne est-elle connectée ? | Filtre HTTP : tout est fermé, sauf la connexion et les fichiers de style |
| 2. Rôle | Son rôle permet-il cette action ? | `@PreAuthorize` sur la méthode du service |
| 3. Ressource | Cette offre, candidature ou filière la concerne-t-elle ? | Début de la méthode du service, à partir de l'`id` demandé |

Masquer un bouton ou un lien ne remplace jamais ces contrôles. L'adresse du tableau de bord contient l'`id` de la
filière, et le niveau 3 le compare à celui du responsable (CA-08.3).

**Réponses (D-15)**, dans cet ordre : visiteur anonyme, page de connexion ; rôle interdit, 403 ; objet inexistant, 404 ;
objet d'autrui, 403 ; action impossible dans l'état actuel, message.
- Un formulaire invalide ne passe pas avant les droits : avant de le réafficher, le contrôleur interroge le service,
  qui répond 403 ou 404 si nécessaire.
- Un étudiant de la filière qui n'a pas candidaté à une offre pourvue reçoit 403 à la lecture (D-13), mais un message
  s'il tente de candidater (D-26). Il en va de même pour une offre publiée dont la date limite est passée
  (D-36).

## 5. Saisies, erreurs et transactions

**Saisies**
- Les limites de D-22 et D-25 sont des constantes de `domaine`, hors des entités. Les formulaires les utilisent dans
  leurs annotations de validation. L'entité refuse aussi toute valeur hors limites.
- Avant le contrôle de longueur, chaque retour à la ligne est ramené à un seul caractère. Le navigateur en envoie deux
  et un texte de 5 000 caractères serait refusé à tort.
- Les messages de saisie sont en français dans `src/main/resources/messages.properties`.

**Erreurs**

| Cas | Origine | Réponse |
|---|---|---|
| Saisie invalide | Formulaire | Formulaire réaffiché avec les valeurs et un message sur le champ |
| Brouillon modifié entre-temps (D-28) | `application` | Formulaire réaffiché avec les valeurs et la demande de recharger l'offre |
| Règle de gestion non respectée | Exception de `domaine`, avec un message en français | Redirection avec le message |
| Doublon ou attente trop longue en base | Exception de Spring | Redirection vers l'accueil avec un message |
| Accès interdit | `AccessDeniedException` | Page 403 |
| Objet inexistant | Exception de `application` | Page 404 |
| Adresse mal formée ou erreur imprévue | Spring | Page d'erreur générale ; le détail va seulement dans le journal technique |

- Une redirection mène toujours à une page que la personne peut encore lire. Exemple : l'étudiant qui candidate à une
  offre devenue pourvue revient à la liste des offres.
- Après une action réussie, une redirection évite un second envoi si la page est rechargée.
- Aucun gestionnaire n'intercepte `Exception` en général : il transformerait un 403 en erreur imprévue.

**Transactions et accès simultanés**
- Une méthode publique de service correspond à une transaction. Une lecture utilise `@Transactional(readOnly = true)`.
- Toute action suit le même ordre : verrouiller, vérifier l'existence, les droits puis l'état, modifier.
- Les verrous sont des `SELECT … FOR UPDATE` (`PESSIMISTIC_WRITE`), dans l'ordre fixé par `donnees.md` § 4.
- Une entité est verrouillée dès sa **première** lecture dans la transaction. Si elle était déjà chargée, Hibernate
  garderait ses anciennes valeurs. Quand il faut d'abord connaître un `id`, la requête ne lit que cet `id`.
- Plusieurs candidatures sont verrouillées une par une, par `id` croissant, pour limiter les blocages croisés.
- **À vérifier :** le comportement de H2 avec ces verrous, par des tests simultanés dans US-04 et US-06.

## 6. Tests

| Suffixe | Portée | Outils | Données |
|---|---|---|---|
| `*Test` | Une classe de `domaine` ou `application`, et les règles AR | JUnit, AssertJ, Mockito, ArchUnit | Objets en mémoire |
| `*IT` | Une requête HTTP jusqu'à la base, les contraintes, les actions simultanées | Spring Boot Test, MockMvc, H2 | Créées par chaque test, base vidée avant |
| `*E2E` | Les parcours P1 et P2, au clavier | Playwright avec Edge, application sur un port libre | Données de démonstration |

- **Emplacement :** `src/test/java`, dans le même paquet que la classe testée. Les règles AR sont à la racine, les
  tests de bout en bout dans `fr.stageflow.e2e`.
- **Nom :** la méthode dit ce qui est attendu, et `@DisplayName` commence par le critère : « CA-06.2 – … ».
- **Données de démonstration :** une propriété les désactive dans les `*IT`, sauf dans ceux qui les vérifient.
- **Mot de passe :** les tests en tirent un au hasard à chaque lancement. Aucun n'est écrit dans le code.
- **Transactions :** un `*IT` n'est pas annulé par `@Transactional`, qui cacherait les erreurs de verrou et de lecture.
- **Indépendance :** chaque classe `*E2E` démarre avec une base neuve. P2 rejoue donc d'abord P1.

**Lancement.** `./mvnw verify` lance tout (D-31) : `*Test` avec Surefire, puis `*IT` et `*E2E` avec Failsafe. Edge doit
être installé. JaCoCo mesure ensuite `domaine` et `application`, les classes métier de D-19, et fait échouer la commande
sous 60 % de lignes couvertes (D-32).

## 7. Intégration continue (D-30)

Le fichier `.github/workflows/verification.yml`, créé dans US-01, contient un seul travail GitHub Actions :

1. il démarre à chaque push, sur toutes les branches ;
2. il installe le JDK 21 et lance `./mvnw verify`, tests de bout en bout compris ;
3. il n'a que le droit de lire le dépôt et n'utilise aucun secret.

SonarQube reste lancé sur le poste, à chaque sprint. **À vérifier dans US-01 :** la présence d'Edge sur la machine de
GitHub et le droit d'exécution de `mvnw`, créé sous Windows. Le travail ne tournera qu'une fois le dépôt publié sur
GitHub par le binôme : l'agent ne fait pas de `push`.

## 8. Dépendances prévues

Elles seront proposées dans le plan de US-01, puis ajoutées au `pom.xml` après validation.

- **Application :** starters Spring Boot `web`, `security`, `data-jpa`, `thymeleaf` et `validation` ; H2.
- **Tests :** `spring-boot-starter-test`, `spring-security-test`, ArchUnit, Playwright.

## 9. Exemple : Lina accepte une candidature (US-06)

```mermaid
sequenceDiagram
    actor Lina
    participant W as web
    participant A as application
    participant P as persistance
    participant D as domaine
    Lina->>W: POST /candidatures/{id}/accepter
    Note over W: Connexion et jeton CSRF vérifiés
    W->>A: accepter(id, Lina)
    Note over A: Rôle étudiant vérifié, transaction ouverte
    A->>P: lire seulement l'id de l'offre (sinon 404)
    A->>P: verrouiller Lina, puis l'offre
    A->>P: lire les id des candidatures concernées, puis les verrouiller une par une
    Note over A: Candidature de Lina ? Sinon 403
    A->>D: accepter, avec l'auteur et la date
    Note over D: Vérifie les règles, change les statuts, ajoute l'historique
    D-->>A: réussi, ou règle non respectée
    Note over A: Tout est enregistré, ou tout est annulé
    A-->>W: fin, ou exception avec message
    W-->>Lina: redirection vers ses candidatures, avec un message
```

Les candidatures concernées sont celle que Lina accepte, puis les autres candidatures actives de Lina et de l'offre. Si
Inès prend le dernier poste juste avant, Lina attend le verrou. Sa candidature, relue ensuite, est déjà
refusée : Lina reçoit un message.
