# US-08 – Bilan

**État :** terminée, en attente de l'acceptation du binôme. La quality gate est passée au 2e contrôle.
**Temps :** début 12:30, fin 12:44 le 2026-12-17, soit 14 min (heures relevées par `date`). La lecture du plan par le
binôme est comprise, la relecture du résultat ne l'est pas.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | 21 ajoutés, T-06.16 complété | 391 / 0 / 0 (173 unitaires, 216 d'intégration, 2 de bout en bout) |
| Couverture de la logique métier | – | 100 % des lignes (542 sur 542) |
| Quality gate | passée au 2e contrôle | passée |
| Bugs / vulnérabilités | 0 / 0 | 0 / 0 |
| Code smells / duplication | 0 / 0,0 % | 0 / 0,0 % |

Couverture SonarQube : 100 % sur le nouveau code, 99,4 % au total. Aucun point de sécurité à revoir.

**Critères d'acceptation :** CA-08.1 réussi, CA-08.2 réussi, CA-08.3 réussi. L'étape 5 de P2 est automatisée au clavier
(T-08.8) : Claire voit les offres pourvues passer de 1 à 2 et le taux de 25,0 % à 50,0 %.

**Écarts avec le plan :**
- Avant le code, les nouveaux tests échouaient à la compilation, faute de `TauxDePlacement`, `TableauDeBordService`,
  `TableauDeBord`, `NombreParStatut` et des méthodes de comptage.
- Premier passage SonarQube : 1 problème, S5853 (deux `assertThat` successifs sur la même page dans T-08.4). Les deux
  vérifications sont réunies en une seule chaîne, sans en changer le contenu, et les étapes 4 et 5 ont été relancées.
- Le texte « N étudiant(s) placé(s) sur M » est construit par le contrôleur plutôt que par la vue, pour tenir dans
  120 caractères.
- Le parcours de la story dans l'application a été fait par requêtes HTTP. L'aspect du tableau et le focus visible
  n'ont pas été regardés dans un navigateur ; le parcours au clavier l'est par T-08.8.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** aucun au plan, validé sans modification.

**Reste à faire ou risque :**
- Un responsable distingue une filière inexistante (404) d'une autre filière (403), comme le veut D-15.
- La présence d'Edge sur la machine de GitHub n'est toujours pas vérifiée.
- Toutes les stories sont faites : reste la clôture.

**À retenir pour le prochain sprint :** deux `assertThat` successifs sur le même objet font échouer la quality gate ;
les chaîner dès l'écriture.
