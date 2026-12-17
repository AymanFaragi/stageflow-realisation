# US-06 – Plan d'implémentation

**Début du sprint :** 2026-12-17 11:15. **Plan :** validé par AF, recommandations retenues.

## Par critère

| Critère | domaine et persistance | application | web et demonstration |
|---|---|---|---|
| CA-06.1 | `Candidature.accepter(deLEtudiant, deLOffre, date)` : acceptée ; autres actives de l'étudiant retirées, auteur l'étudiant, `automatique` (D-07). Colonne `automatique` dans `changement_candidature` et `changement_offre` | `CandidatureService.accepter` avec les verrous de `donnees.md` § 4 ; `CandidatureDetail` reçoit `id` et `acceptable` ; le tuteur lit les postes attribués « x sur n » | `POST /candidatures/{id}/accepter` ; bouton « Accepter ce stage » sur une candidature retenue ; retour à « Mes candidatures » avec confirmation ou message |
| CA-06.2 | Dernier poste : `Offre.pourvoir` (méthode du paquet, automatique) ; autres actives de l'offre refusées automatiquement (D-08) | Noms d'auteur selon le lecteur (D-14, D-24) : tuteur, nom complet ; responsable, « un étudiant » pour un étudiant ; étudiant, son nom ou « un étudiant » ; « (automatique) » ajouté | Les fragments d'historique affichent le texte préparé |
| CA-06.3 | Refus, dans l'ordre : stage déjà accepté (D-06), offre pourvue, candidature non retenue, aucun poste libre (I-08) ; `Candidature.empechement` refuse aussi la candidature d'un étudiant déjà placé | 404, puis 403 si la candidature est d'un autre étudiant ; rôle tuteur ou responsable : 403 par `@PreAuthorize` | Message sur la liste de l'étudiant |

**Transitions :** candidature retenue → acceptée ; active → retirée (auto) ; active → refusée (auto) ; offre publiée →
pourvue (auto). **Décisions :** D-04, D-06, D-07, D-08, D-13, D-14, D-15, D-16, D-24.

## Droits

| Adresse | Anonyme | Tuteur, responsable | Autre étudiant | Étudiant de la candidature |
|---|---|---|---|---|
| `POST /candidatures/{id}/accepter` | connexion | 403 | 403 | acceptation, ou message |

Candidature inexistante : 404. `POST` sans jeton CSRF : 403.

## Choix

- Une requête lit seulement les `id` de l'offre et de l'étudiant de la candidature : 404 ou 403 avant tout verrou. Un
  autre étudiant ne verrouille ainsi jamais les candidatures de Lina. Écart léger avec `architecture.md` § 9, sans
  risque : le propriétaire d'une candidature ne change jamais.
- Verrous : l'étudiant, l'offre, puis les `id` de la candidature, des autres actives de l'étudiant et des actives de
  l'offre, une par une par `id` croissant. Ensuite seulement, lecture de toutes ses candidatures et de toutes celles de
  l'offre, pour compter postes attribués et stages acceptés.
- Lina et Inès simultanées : la seconde attend le verrou de l'offre, relit, et reçoit « Cette offre est pourvue… ».
- `automatique` est `BOOLEAN NOT NULL DEFAULT FALSE` : les insertions SQL des tests restent valables ; les entités
  écrivent toujours la valeur.
- Démonstration : O6 passe par les vraies actions (création et soumission par Paul, publication par Claire, candidatures
  de Noé et Hugo, Noé retenu par Paul, Hugo en étude par Nadia, acceptation de Noé). Hugo O6 refusée et Noé O1 retirée
  en découlent. Le constructeur `Offre(…, statut)` reste pour les tests seulement. T-02.18, T-03.17, T-04.18 et
  T-05.14 sont mis à jour pour suivre `donnees.md` § 6 (choix B).
- Les aides clavier de P1 passent dans `SocleParcours`, dont héritent `ParcoursPublicationE2E` et `ParcoursPlacementE2E`.

**Dépendances ajoutées :** aucune.

**Ordre :** tests en échec → code → relecture → `clean verify` → essai dans l'interface → SonarQube → bilan.

## Risques et limites

- Comportement de H2 avec plusieurs verrous de suite : vérifié par T-06.14.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.
- **Pas fait :** retrait manuel et retrait de Hugo sur O4 (US-07) ; tableau de bord et étape 5 de P2 (US-08).
