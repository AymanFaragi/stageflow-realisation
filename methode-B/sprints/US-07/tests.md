# US-07 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-07.1 | unitaire | CA-07.1 | Lina retire une candidature soumise, puis une en étude | Retirée ; ligne : Lina, ancien statut → retirée, non automatique ; `peutEtreRetiree` vrai avant, faux après |
| T-07.2 | unitaire | CA-07.1 | Lina, 5 actives, en retire une | 4 actives ; `empechement` vide pour une nouvelle offre publiée, message « 5 actives » juste avant |
| T-07.3 | unitaire | CA-07.2 | Retirer une retenue, acceptée, refusée, retirée | Message ; statut et historique inchangés |
| T-07.4 | unitaire | CA-07.2 | Service : candidature absente ; d'un autre étudiant ; verrou | 404 ; 403 sans changement ; lecture par `findVerrouilleeById` avant toute autre |
| T-07.5 | intégration | CA-07.1 | Lina, 5 actives, retire la soumise ; puis l'en étude | Statut en base ; confirmation ; « 4 candidatures actives » ; détail : « Lina Morel », ancien statut → Retirée ; nouvelle candidature enregistrée |
| T-07.6 | intégration | CA-07.2 | Lina retire une retenue, acceptée, refusée, retirée | Message ; rien ne change ; pas de bouton « Retirer » |
| T-07.7 | intégration | CA-07.2 | Hugo, Paul, Claire retirent la candidature de Lina ; anonyme ; sans CSRF ; inexistante | 403 ; connexion ; 403 ; 404 ; rien ne change |
| T-07.8 | intégration | CA-07.2 | Paul retient dans la transaction du test, qui garde le verrou ; Lina retire pendant ce temps | Lina attend, puis message ; candidature retenue ; 3 lignes d'historique |
| T-07.9 | intégration | CA-07.1 | Données de démonstration | Hugo O4 retirée par Hugo, non automatique ; T-04.18 et T-05.14 mis à jour (choix B) |

- **Données utilisées :** `JeuDeDonnees` et `SocleTraitement.candidatureDans`, dans une base vidée avant chaque test ;
  T-07.9 lit les données de démonstration.
- **Classes :** `RetraitTest`, `RetraitServiceTest`, `RetraitIT`, `AccesRetraitIT`, `RetraitSimultaneIT` ; T-07.9 dans
  `DonneesDemonstrationIT`.
- **Limite :** 5 actives (refus), puis 4 (candidature acceptée), dans T-07.2 et T-07.5.
- **Non testé automatiquement :** aspect du bouton et focus visible, vérifiés dans l'interface.
- **Commande :** `./mvnw clean verify`
