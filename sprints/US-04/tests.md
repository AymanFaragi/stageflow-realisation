# US-04 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-04.1 | unitaire | CA-04.1 | Envoi avec 4 actives et une refusée | Soumise ; historique : Lina, date, aucun → soumise |
| T-04.2 | unitaire | CA-04.2 | Lettre absente, vide, blanche, de 1, 5 000 et 5 001 caractères | Acceptée ou refusée selon la limite |
| T-04.3 | unitaire | CA-04.2 | 4 puis 5 actives ; chacun des six statuts | Seules soumise, en étude et retenue comptent |
| T-04.4 | unitaire | CA-04.2 | Déjà candidaté, pour chaque statut | Refus |
| T-04.5 | unitaire | CA-04.2 | Offre en brouillon, soumise, pourvue ou d'une autre filière | Refus |
| T-04.6 | unitaire | CA-04.2, 04.3 | Service : objet absent, offre interdite, candidature d'autrui | 404, 403, 403 |
| T-04.7 | intégration | CA-04.1 | Lina, 4 actives et une refusée, envoie 5 000 caractères avec retours à la ligne | 5 actives ; liste, détail, historique à l'heure de Paris |
| T-04.8 | intégration | CA-04.2 | Lettre vide, blanche ou de 5 001 caractères | Message sur le champ, saisie conservée, rien en base |
| T-04.9 | intégration | CA-04.2 | Déjà candidaté (soumise, retirée, refusée) ; 5 actives ; offre pourvue | Message visible, rien en base |
| T-04.10 | intégration | CA-04.2 | Offre en brouillon, soumise ou de Gestion, avec lettre valide ou non | 403, rien en base |
| T-04.11 | intégration | CA-04.3 | Hugo, Marc, Paul et Claire demandent la candidature de Lina ; liste de Hugo | 403 ; absente de la liste |
| T-04.12 | intégration | CA-04.2, 04.3 | Anonyme ; tuteur et responsable qui candidatent ; sans CSRF ; objet inexistant | Connexion ; 403 ; 403 ; 404 |
| T-04.13 | intégration | CA-04.2 | Même candidature envoyée deux fois au même instant | Une seule enregistrée, message pour l'autre |
| T-04.14 | intégration | CA-04.2 | Avec 4 actives, deux offres au même instant | Une seule enregistrée, message pour l'autre |
| T-04.15 | intégration | CA-04.2 | Verrou tenu trop longtemps ; doublon refusé par la base | Message visible sur `/offres`, rien de plus en base |
| T-04.16 | intégration | CA-04.1, 04.2 | Page de l'offre : ouverte, déjà candidatée, 5 actives, pourvue avec ou sans candidature | Formulaire, explication, ou 403 sans candidature |
| T-04.17 | intégration | CA-04.1 | Lettre contenant du HTML ; liste vide | Texte échappé ; message |
| T-04.18 | intégration | CA-04.1, 04.2 | Contraintes I-03 et I-04 ; candidatures de démonstration | Refus en base ; données conformes |

- **Données utilisées :** créées par `JeuDeDonnees` dans une base vidée avant chaque test ; données de démonstration
  pour la fin de T-04.18. Les statuts pas encore atteignables sont écrits directement, dans les tests seulement.
- **Non testé automatiquement :** la visibilité du focus et l'aspect des pages, vérifiés dans l'interface. Aucun nouveau
  test de bout en bout : P2 se termine avec US-06. P1 est relancé.
- **Commande :** `./mvnw clean verify`
