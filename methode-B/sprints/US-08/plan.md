# US-08 – Plan d'implémentation

**Début du sprint :** 2026-12-17 12:30. **Plan :** validé par AF, recommandations retenues.

## Par critère

| Critère | domaine et persistance | application | web |
|---|---|---|---|
| CA-08.1 | `TauxDePlacement.calculer(places, etudiants)` : `Optional<BigDecimal>` à une décimale, arrondi au dixième, 0,05 vers le haut (D-20, `donnees.md` § 5) ; comptages en base : offres par statut d'une filière (projection `NombreParStatut`), candidatures aux offres de la filière, étudiants, étudiants placés | `TableauDeBordService.consulter(filiereId, responsable)`, en lecture seule, renvoie le record `TableauDeBord` | `GET /filieres/{id}/tableau-de-bord` (`TableauDeBordController`), vue `filiere/tableau-de-bord.html`, lien « Tableau de bord de ma filière » sur l'accueil du responsable ; le contrôleur met le taux en forme (« 33,3 % ») |
| CA-08.2 | Aucun étudiant : vide ; aucun placé : 0,0 | Statut absent du comptage : 0 | Vide : « – » |
| CA-08.3 | – | `@PreAuthorize` responsable ; filière inexistante : 404 ; autre filière : 403, avant tout comptage | Anonyme : page de connexion |

**Décisions :** D-12, D-15, D-20. **Transitions :** aucune.

## Droits

| `GET /filieres/{id}/tableau-de-bord` | Anonyme | Étudiant, tuteur | Responsable d'une autre filière | Responsable de la filière |
|---|---|---|---|---|
| Filière existante | connexion | 403 | 403 | indicateurs |
| Filière inexistante | connexion | 403 | 404 | – |

## Choix

- L'adresse contient l'`id` de la filière (`architecture.md` § 4). Le niveau 3 le compare à celui du responsable.
- Tous les nombres sont comptés en base, sans charger d'entité ni poser de verrou : c'est une lecture seule.
- D-12 est respecté : le responsable ne lit que des nombres pour les brouillons et les candidatures.
- Le taux est suivi de « (1 étudiant placé sur 4) ». Le nombre et « % » sont séparés par une espace insécable.
- Les données de démonstration donnent déjà les tableaux de bord de `donnees.md` § 6 : rien n'y est ajouté.
- L'étape 5 de P2 complète T-06.16 dans `ParcoursPlacementE2E` : aucune assertion existante n'est retirée.

**Dépendances ajoutées :** aucune.

**Ordre :** tests en échec → code → relecture → `clean verify` → essai dans l'interface → SonarQube → bilan.

## Risques et limites

- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.
- P2 s'allonge de deux lectures du tableau de bord.
- **Pas fait :** filtre par période, export, historique des indicateurs ; le besoin ne les demande pas.
