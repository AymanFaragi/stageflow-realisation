# US-07 – Plan d'implémentation

**Début du sprint :** 2026-12-17 12:13. **Plan :** validé par AF, recommandations retenues.

## Par critère

| Critère | domaine et persistance | application | web et demonstration |
|---|---|---|---|
| CA-07.1 | `Candidature.retirer(date)` : soumise ou en étude → retirée, auteur l'étudiant, non automatique (RG-02) ; `peutEtreRetiree()` | `CandidatureService.retirer(id, etudiant)` : verrou de la candidature, 404, 403, puis règle ; `CandidatureDetail` reçoit `retirable` | `POST /candidatures/{id}/retirer` (`RetraitController`) ; bouton « Retirer cette candidature » sur le détail ; retour à « Mes candidatures » avec confirmation ; Hugo retire O4 dans `DonneesDemonstration` |
| CA-07.2 | Retenue, acceptée, refusée ou retirée → `RegleNonRespecteeException` « Seule une candidature soumise ou en étude peut être retirée. » (EF-09, D-04, D-06) | Rôle autre qu'étudiant : 403 par `@PreAuthorize` ; autre étudiant : 403 ; règle vérifiée sur la candidature relue sous verrou (D-16) | Message sur « Mes candidatures » |

**Transition :** soumise, en étude → retirée, par son étudiant (`donnees.md` § 3). **Décisions :** D-04, D-06, D-07,
D-15, D-16.

## Droits

| Adresse | Anonyme | Tuteur, responsable | Autre étudiant | Étudiant de la candidature |
|---|---|---|---|---|
| `POST /candidatures/{id}/retirer` | connexion | 403 | 403 | retrait, ou message |

Candidature inexistante : 404. `POST` sans jeton CSRF : 403.

## Choix

- Verrou de la seule candidature (`donnees.md` § 4), par `findVerrouilleeById`, comme le traitement par le tuteur. Si
  Paul retient au même instant, Lina attend, relit la candidature retenue et reçoit un message.
- Écart avec l'acceptation : Hugo verrouille brièvement la candidature de Lina avant son 403. Sans risque, une seule
  ligne est concernée.
- Données de démonstration : Hugo retire O4 par la vraie action (`donnees.md` § 6). T-04.18 et T-05.14 sont mis à jour
  (choix B). Les tableaux de bord attendus ne changent pas.
- Après un retrait ou un refus, retour à « Mes candidatures », qui affiche le nombre d'actives.

**Dépendances ajoutées :** aucune.

**Ordre :** tests en échec → code → relecture → `clean verify` → essai dans l'interface → SonarQube → bilan.

## Risques et limites

- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.
- **Pas fait :** tableau de bord et étape 5 de P2 (US-08). Aucun test de bout en bout : US-07 ne termine aucun parcours.
