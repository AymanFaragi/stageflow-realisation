# US-08 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-08.1 | unitaire | CA-08.1, CA-08.2 | Taux : 1 sur 3 ; 0 sur 1 ; 4 sur 4 ; 0 étudiant | 33,3 ; 0,0 ; 100,0 ; vide |
| T-08.2 | unitaire | CA-08.1 | Limite d'arrondi : 1 sur 400 (0,25) ; 1 sur 401 (0,249…) ; 1 sur 6 | 0,3 ; 0,2 ; 16,7 |
| T-08.3 | unitaire | CA-08.2, CA-08.3 | Service : statuts absents ; filière inexistante ; autre filière | Zéros ; 404 ; 403 sans aucun comptage |
| T-08.4 | intégration | CA-08.1 | Informatique ramenée à 3 étudiants, 7 offres (2 brouillons, 1 soumise, 3 publiées, 1 pourvue), 9 candidatures de tous statuts dont 1 acceptée ; des offres et candidatures en Gestion | 2, 1, 3, 1, 9 et « 33,3 % », aucune donnée de Gestion |
| T-08.5 | intégration | CA-08.2 | Yves : Gestion sans offre ni candidature, un étudiant ; responsable d'une filière sans étudiant | Tout à 0 et « 0,0 % » ; tout à 0 et « – » |
| T-08.6 | intégration | CA-08.3 | Lina, Paul, Yves sur Informatique ; Claire sur Gestion ; anonyme ; Claire puis Lina sur une filière inexistante | 403 ; 403 ; connexion ; 404 ; 403 |
| T-08.7 | intégration | CA-08.1 | Données de démonstration : Claire, puis Yves | Les tableaux de bord de `donnees.md` § 6 |
| T-08.8 | bout en bout | CA-08.1 | P2, étape 5, au clavier : Claire lit son tableau de bord avant l'étape 1 et après l'étape 4 | Pourvues 1 → 2 ; taux 25,0 % → 50,0 % |

- **Données utilisées :** `JeuDeDonnees`, base vidée avant chaque test, et une aide nouvelle qui crée une filière sans
  étudiant avec son responsable ; T-08.7 et T-08.8 lisent les données de démonstration.
- **Classes :** `TauxDePlacementTest`, `TableauDeBordServiceTest`, `TableauDeBordIT`, `AccesTableauDeBordIT` ; T-08.7
  dans `DonneesDemonstrationIT` ; T-08.8 complète T-06.16 dans `ParcoursPlacementE2E` (choix validé).
- **Limites :** arrondi juste avant et juste après 0,05 (T-08.2) ; 0 étudiant et 0 placé (T-08.5).
- **Non testé automatiquement :** aspect du tableau et focus visible, vérifiés dans l'interface.
- **Commande :** `./mvnw clean verify`
