# US-03 – Bilan

**État :** terminée et acceptée par AF, qui a marqué S3577 « Accepté » dans SonarQube.
**Temps :** début 23:07, fin 23:51 le 2026-12-16, soit 44 min, lecture du plan par le binôme comprise et relecture
du résultat non comprise.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | 49 ajoutés | 188 / 0 / 0 (68 unitaires, 119 d'intégration, 1 de bout en bout) |
| Couverture de la logique métier | – | 100 % des lignes (281 sur 281) |
| Quality gate | passée après la décision sur S3577 | passée |
| Bugs / vulnérabilités | 0 / 0 | 0 / 0 |
| Code smells / duplication | 0 (1 accepté) / 0,0 % | 0 (1 accepté) / 0,0 % |

Couverture SonarQube : 99,6 % sur le nouveau code, 99,1 % au total. Aucun point de sécurité à revoir.

**Critères d'acceptation :** CA-03.1 réussi, CA-03.2 réussi, CA-03.3 réussi.

**S3577 :** SonarQube veut qu'une classe de test finisse par `Test` ou `IT`. `ParcoursPublicationE2E` suit le suffixe
`*E2E`, fixé par `projet.md` § 3 et `architecture.md` § 6. Le binôme garde la convention et accepte ce point.

**Écarts avec le plan :**
- `ContenuOffre` et `OffreForm` modifiés : leurs contrôles de texte servent aussi au motif, au lieu d'être recopiés.
- `SocleFiliere` ajouté : gestes communs aux deux classes de tests du responsable.
- T-03.16 est dans `SoumissionSimultaneeIT`, qui sait déjà tenir un verrou.
- Après SonarQube (S5961), T-03.18 est découpé en cinq étapes, sans vérification retirée.
- Sur un écran étroit, la colonne « Motif » était illisible : le tableau d'historique défile maintenant.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** aucun.

**Reste à faire ou risque :**
- O6 (pourvue) n'a pas d'historique avant US-06 ; le constructeur provisoire d'`Offre` reste jusque-là.
- Edge sur la machine de GitHub n'est pas vérifié : T-03.18 en dépend à chaque `push`.
- Le fragment `offres/historique.html` montre les motifs : il ne doit jamais servir tel quel à un étudiant (D-27).

**À retenir pour le prochain sprint :** S3577 reviendra avec le test du parcours P2 (US-06) et sera à accepter de
nouveau.
