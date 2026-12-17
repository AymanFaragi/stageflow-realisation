# US-05 – Plan d'implémentation

**Début du sprint :** 2026-12-17 10:32. **Plan :** validé par AF, recommandations retenues.

## Par critère

| Critère | domaine et persistance | application | web et demonstration |
|---|---|---|---|
| CA-05.1 | `Candidature` : actions `mettreEnEtude`, `retenir`, `refuser`, qui changent le statut et écrivent l'historique (RG-02, AR-09) ; `CandidatureRepository` : verrou, candidatures d'une offre | `CandidatureEntrepriseService` : lister les candidatures d'une offre, consulter, les trois actions | Section « Candidatures reçues » sur la page de l'offre du tuteur ; page `/entreprise/candidatures/{id}` avec nom, lettre, statut, historique et boutons utiles ; l'étudiant voit le statut sur ses pages actuelles |
| CA-05.2 | `retenir` ignore le nombre de postes (D-09) | – | – |
| CA-05.3 | Mettre en étude : seulement soumise ; retenir ou refuser : seulement en étude (D-10) ; sinon exception avec message | Ordre : verrou de la candidature, 404, 403 si l'offre est d'une autre entreprise (D-11), règle | Retour sur la candidature avec le message |

**Transitions :** soumise → en étude, en étude → retenue, en étude → refusée.
**Décisions :** D-09, D-10, D-11, D-14, D-15, D-16, D-29.

## Droits

| Adresse | Anonyme | Étudiant, responsable | Tuteur d'une autre entreprise | Tuteur de l'entreprise |
|---|---|---|---|---|
| `GET /entreprise/candidatures/{id}` | connexion | 403 | 403 | lecture |
| `POST …/{id}/etudier`, `…/retenir`, `…/refuser` | connexion | 403 | 403 | action, ou message |

Objet inexistant : 404. `POST` sans jeton CSRF : 403. Le responsable ne voit jamais les candidatures (D-12).

## Choix

- Le tuteur arrive aux candidatures par l'offre. Elles sont toutes listées, de tout statut, de la plus ancienne à la
  plus récente.
- Après une action, réussie ou refusée, le tuteur revient sur la candidature avec une confirmation ou le message.
- Deux tuteurs qui agissent en même temps : le verrou les fait passer l'un après l'autre, le second relit le statut et
  reçoit un message (D-16).
- Démonstration : Inès O1 retenue par Nadia, Inès O3 en étude par Marc, Inès O5 en étude par Paul, Hugo O5 refusée
  par Paul, par les vraies actions. T-04.18 est mis à jour pour ces quatre lignes (décision du binôme, choix B).

**Dépendances ajoutées :** aucune.

**Ordre :** tests en échec → code → relecture → `clean verify` → essai dans l'interface → SonarQube → bilan.

## Risques et limites

- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.
- **Pas fait :** acceptation, effets automatiques et nom masqué d'un autre étudiant (US-06) ; retrait (US-07).
