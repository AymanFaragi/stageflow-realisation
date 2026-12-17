# US-06 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-06.1 | unitaire | CA-06.1 | Retenue sur une offre de 2 postes, aucun attribué, avec 3 autres : soumise, en étude, retenue | Acceptée, non automatique ; les 3 autres retirées, auteur Lina, automatique ; offre publiée |
| T-06.2 | unitaire | CA-06.1 | Lina a aussi une refusée et une retirée ; un autre étudiant est actif sur l'offre non pleine | Inchangées |
| T-06.3 | unitaire | CA-06.2 | Dernier poste : 1 sur 1, et 2 postes dont 1 déjà attribué | Offre pourvue, auteur Lina, automatique ; actives de l'offre refusées, automatique ; finales inchangées |
| T-06.4 | unitaire | CA-06.3 | Accepter une soumise, en étude, refusée, retirée, acceptée | Message ; statut et historique inchangés |
| T-06.5 | unitaire | CA-06.3 | Stage déjà accepté ; offre pourvue ; offre publiée mais pleine | Message ; rien ne change |
| T-06.6 | unitaire | CA-06.3 | `empechement` avec un stage accepté | Message D-06 |
| T-06.7 | unitaire | CA-06.3 | Service : candidature absente ; d'un autre étudiant ; ordre des verrous | 404 ; 403 sans verrou ; étudiant, offre, candidatures par `id` croissant |
| T-06.8 | unitaire | CA-06.2 | Nom de l'auteur selon le lecteur, avec ou sans « automatique » | Tuteur : nom ; responsable : « un étudiant » ; étudiant : son nom ou « un étudiant » |
| T-06.9 | intégration | CA-06.1 | Lina accepte « Développeur Java » (2 postes) | Statuts en base ; confirmation ; 3 retirées dans sa liste ; « Lina Morel (automatique) » ; Paul lit « 1 sur 2 » ; offre publiée |
| T-06.10 | intégration | CA-06.2 | Dernier poste, Inès retenue, Hugo en étude | Offre pourvue ; Inès et Hugo refusées, automatique ; Inès et Hugo lisent l'offre, Noé 403 ; Paul lit « Lina Morel (automatique) » ; Claire, Inès, Hugo lisent « un étudiant (automatique) », jamais « Lina » |
| T-06.11 | intégration | CA-06.3 | Lina accepte une soumise, en étude, refusée, retirée | Message ; rien ne change ; pas de bouton « Accepter » |
| T-06.12 | intégration | CA-06.3 | Lina, placée, candidate ailleurs | Message ; aucune candidature ; formulaire remplacé par l'explication |
| T-06.13 | intégration | CA-06.3 | Hugo, Paul, Claire acceptent ; anonyme ; sans CSRF ; candidature inexistante | 403 ; connexion ; 403 ; 404 ; rien ne change |
| T-06.14 | intégration | CA-06.3 | Lina et Inès acceptent le dernier poste en même temps, verrou de l'offre tenu par le test | Une seule réussit ; message pour l'autre ; perdante refusée, automatique ; ses autres candidatures inchangées ; une seule acceptée |
| T-06.15 | intégration | CA-06.2 | Données de démonstration | O6 a son historique ; Noé accepté ; Hugo O6 refusée par Noé (automatique) ; Noé O1 retirée (automatique) ; I-09 vrai ; T-02.18, T-03.17, T-04.18, T-05.14 mis à jour (choix B) |
| T-06.16 | bout en bout | CA-06.1, CA-06.2 | P2, étapes 1 à 4, au clavier, après P1 | « Développeur Java » acceptée et pourvue ; « Testeur logiciel » retirée |

- **Données utilisées :** `JeuDeDonnees` et `SocleTraitement.candidatureDans`, dans une base vidée avant chaque test ;
  P2 part des données de démonstration.
- **Classes :** `AcceptationTest`, `AcceptationServiceTest`, `AuteurAfficheTest`, `AcceptationIT`,
  `AccesAcceptationIT`, `AcceptationSimultaneeIT`, `ParcoursPlacementE2E` ; T-06.15 dans `DonneesDemonstrationIT` ;
  aides clavier dans `SocleParcours`.
- **Non testé automatiquement :** aspect des pages et focus visible, vérifiés dans l'interface.
- **Commande :** `./mvnw clean verify`
