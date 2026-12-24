# US-05 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-05.1 | unitaire | CA-05.1 | Les trois passages permis | Nouveau statut ; historique : auteur, date, ancien → nouveau |
| T-05.2 | unitaire | CA-05.3 | Chacun des six statuts × trois actions, hors passages permis (15 cas) | Refus avec message ; statut et historique inchangés |
| T-05.3 | unitaire | CA-05.2 | Retenir sur une offre d'un poste ayant déjà une candidature retenue | Permis |
| T-05.4 | unitaire | CA-05.3 | Service : candidature absente ; offre d'une autre entreprise (consulter, chaque action) | 404 ; 403 |
| T-05.5 | unitaire | CA-05.1 | Boutons proposés selon le statut | Soumise : mettre en étude ; en étude : retenir, refuser ; autres : aucun |
| T-05.6 | intégration | CA-05.1 | Nadia ouvre l'offre de Paul puis la candidature de Lina | Liste des candidatures ; nom, lettre et statut de Lina |
| T-05.7 | intégration | CA-05.1 | Nadia fait chacun des trois passages | Statut en base ; historique « Nadia Leroux » à l'heure de Paris ; Lina voit le statut et la ligne |
| T-05.8 | intégration | CA-05.2 | Offre d'un poste, Lina retenue, Hugo en étude ; Paul retient Hugo | Deux retenues ; offre publiée ; 0 acceptée |
| T-05.9 | intégration | CA-05.3 | Paul retient ou refuse une soumise ; chaque action sur retenue, acceptée, refusée, retirée | Message visible ; rien ne change |
| T-05.10 | intégration | CA-05.3 | Marc lit la candidature ou fait chaque action | 403 ; rien ne change |
| T-05.11 | intégration | CA-05.3 | Lina et Claire lisent ou agissent ; anonyme ; sans CSRF ; candidature inexistante | 403 ; connexion ; 403 ; 404 |
| T-05.12 | intégration | CA-05.3 | Paul retient et Nadia refuse au même instant | Une seule réussit ; message pour l'autre ; une ligne d'historique ajoutée |
| T-05.13 | intégration | CA-05.1 | Lettre contenant du HTML ; offre sans candidature | Texte échappé ; message « aucune candidature » |
| T-05.14 | intégration | CA-05.1 | Données de démonstration | Statuts et historique de `donnees.md` § 6 atteignables avec US-05 ; T-04.18 mis à jour (choix B) |

- **Données utilisées :** créées par `JeuDeDonnees` dans une base vidée avant chaque test. Les statuts atteignables
  passent par les vraies actions ; acceptée et retirée sont écrites directement, dans les tests seulement.
- **Classes :** `TraitementCandidatureTest`, `CandidatureEntrepriseServiceTest`, `TraitementCandidatureIT`,
  `AccesTraitementIT`, `TraitementSimultaneIT` ; T-05.14 s'ajoute à `DonneesDemonstrationIT`.
- **Non testé automatiquement :** le focus et l'aspect des pages, vérifiés dans l'interface. Aucun nouveau test de
  bout en bout : P2 se termine avec US-06. P1 est relancé.
- **Commande :** `./mvnw clean verify`
