# US-06 – Bilan

**État :** terminée et acceptée par AF. La quality gate est passée après la décision du binôme sur 3 problèmes
SonarQube des tests de bout en bout.
**Temps :** début 11:15, fin 12:02 le 2026-12-17, soit 47 min. La lecture des plans et de la question sur les tests
par le binôme est comprise, la relecture du résultat ne l'est pas.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | 34 ajoutés | 346 / 0 / 0 (152 unitaires, 192 d'intégration, 2 de bout en bout) |
| Couverture de la logique métier | – | 100 % des lignes (504 sur 504) |
| Quality gate | passée au 3e contrôle, après la décision du binôme | passée |
| Bugs / vulnérabilités | 0 / 0 | 0 / 0 |
| Code smells / duplication | 0 (1 faux positif, 2 acceptés) / 0,0 % | 0 / 0,0 % |

Couverture SonarQube : 99,5 % sur le nouveau code, 99,4 % au total. Aucun point de sécurité à revoir.

**Critères d'acceptation :** CA-06.1 réussi, CA-06.2 réussi, CA-06.3 réussi.

**Verrous :** avec H2, deux acceptations simultanées du dernier poste passent l'une après l'autre. La seconde relit,
trouve l'offre pourvue et reçoit un message ; sa candidature a été refusée automatiquement (T-06.14).

**Écarts avec le plan :**
- Avant le code, les nouveaux tests échouaient à la compilation, faute de classes et de méthodes.
- T-04.3 contredisait D-06 : son cas « acceptée » attend désormais le refus (décision du binôme, option A).
- Trois défauts de mise en place dans les tests de ce sprint, corrigés sur décision du binôme : simulacre Mockito créé
  dans un `when` (T-06.7), candidature envoyée à une offre déjà pourvue (T-06.5), contexte Spring partagé par les deux
  classes `*E2E`, réglé par `@DirtiesContext` sur `SocleParcours`.
- Premier passage SonarQube : 7 problèmes. Corrigés : `orElseThrow` sans usage du résultat (S2201) dans
  `CandidatureService`, trois lambdas d'`AcceptationTest` à plusieurs appels (S5778), sans changer les assertions.
- Inès et Noé ont été ajoutés aux comptes de `JeuDeDonnees`, utiles à CA-06.2 et T-06.14.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** T-04.3 en contradiction avec D-06, et les trois défauts de tests
ci-dessus, signalés avant correction. Au résultat : S2699 marqué « Faux positif » et les deux S3577 « Accepté » dans
SonarQube par le binôme.

**Reste à faire ou risque :**
- S2699 sur `ParcoursPublicationE2E` (assertions dans `SocleParcours`) et S3577 sur les deux classes `*E2E` sont
  marqués dans SonarQube : ils reviendront si ces fichiers changent beaucoup.
- US-07 : retrait manuel, et retrait de Hugo sur O4 dans les données de démonstration.
- Le parcours de la story dans l'application a été fait par requêtes HTTP ; le clavier est couvert par P2.
- La présence d'Edge sur la machine de GitHub n'est toujours pas vérifiée.

**À retenir pour le prochain sprint :** SonarQube ne suit pas les assertions placées dans une classe parente des tests,
et perd le statut d'un problème quand un fichier change beaucoup.
