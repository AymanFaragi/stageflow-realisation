# US-07 – Bilan

**État :** terminée, en attente de l'acceptation du binôme. La quality gate est passée au 2e contrôle.
**Temps :** début 12:13, fin 12:25 le 2026-12-17, soit 12 min (heures relevées par `date`). La lecture du plan par le
binôme est comprise, la relecture du résultat ne l'est pas.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | 24 ajoutés | 370 / 0 / 0 (162 unitaires, 206 d'intégration, 2 de bout en bout) |
| Couverture de la logique métier | – | 100 % des lignes (515 sur 515) |
| Quality gate | passée au 2e contrôle | passée |
| Bugs / vulnérabilités | 0 / 0 | 0 / 0 |
| Code smells / duplication | 0 / 0,0 % | 0 / 0,0 % |

Couverture SonarQube : 100 % sur le nouveau code, 99,4 % au total. Aucun point de sécurité à revoir.

**Critères d'acceptation :** CA-07.1 réussi, CA-07.2 réussi.

**Verrous :** avec H2, le retrait de Lina attend le verrou pris par Paul, qui retient la candidature. Lina relit
ensuite la candidature retenue et reçoit un message (T-07.8).

**Écarts avec le plan :**
- Avant le code, les nouveaux tests échouaient à la compilation, faute de `retirer`, `peutEtreRetiree` et
  `CandidatureService.retirer`.
- Premier passage SonarQube : 1 problème, S1192 (le texte « Candidature d'un autre étudiant » répété trois fois dans
  `CandidatureService`). Il est corrigé par une constante, et les étapes 4 et 5 ont été relancées.
- Le parcours de la story dans l'application a été fait par requêtes HTTP. L'aspect du bouton et le focus visible
  n'ont pas été regardés dans un navigateur.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** aucun au plan, validé sans modification.

**Reste à faire ou risque :**
- `RetraitController` et `AcceptationController` ont la même forme. SonarQube n'y voit pas de duplication ; les
  regrouper serait une évolution à décider.
- La présence d'Edge sur la machine de GitHub n'est toujours pas vérifiée.
- US-08 : tableau de bord et étape 5 de P2.

**À retenir pour le prochain sprint :** un texte répété dans trois méthodes d'un service suffit à faire échouer la
quality gate. Le mettre en constante dès qu'il revient une deuxième fois.
