# US-09 – Bilan

**État :** terminée et acceptée par AF. La quality gate est passée au 2e contrôle.
**Temps :** début 19:03, fin 20:02 le 2026-12-17, soit 59 min (heures relevées par `date`). Ce temps comprend un arrêt pour
le plan modifié, un arrêt pendant lequel SonarQube était éteint, et deux analyses d'environ 12 min chacune.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | 33 ajoutés ; T-02.3, T-03.1 à T-03.5 et P1 complétés | 424 / 0 / 0 (187 unitaires, 235 d'intégration, 2 de bout en bout) |
| Couverture de la logique métier | – | 100 % des lignes (583 sur 583) |
| Quality gate | passée au 2e contrôle | passée |
| Bugs / vulnérabilités | 0 / 0 | 0 / 0 |
| Code smells / duplication | 0 / 0,0 % | 0 / 0,0 % |

Couverture SonarQube : 100 % sur le nouveau code, 99,5 % au total. Aucun point de sécurité à revoir.

**Critères d'acceptation :** CA-09.1 réussi, CA-09.2 réussi, CA-09.3 réussi. P1 est automatisé au clavier avec la date
limite à J+30 (T-09.16).

**Écarts avec le plan :**
- Le plan validé a dû changer en cours de génération : trois tests existants soumettaient un brouillon sans date limite.
  AF a validé l'option A (date du jour déduite de l'instant de l'action par le domaine) et un complément de ces trois
  tests ; la ligne C-01 d'`architecture.md` § 3 est mise à jour.
- Une partie du code a été écrite avant les nouveaux tests. L'échec des tests contre le code d'origine a été constaté
  ensuite, en mettant `src/main` de côté : compilation impossible faute de `Offre.creer` avec date et du constructeur daté.
- Pour garder les autres tests intacts, d'anciennes signatures restent, utilisées surtout par les tests : `Offre.creer`
  et `modifier` sans date, `empechement` sans instant, constructeurs des services sans horloge.
- L'étudiant reçoit la date limite avec `SituationCandidature`, et non `OffreDetail`, que T-01.4 compare en entier.
- P1 échouait d'abord : `setLocale("fr-FR")` ne change pas l'ordre du champ date d'Edge, qui donnait 2027-12-01 pour
  « 16012027 ». Edge est lancé avec `--lang=fr-FR`.
- Premier passage SonarQube : 1 problème, S5778 dans T-09.5 (deux appels dans la lambda d'`assertThatThrownBy`). La
  liste vide est sortie de la lambda, sans changer le test, et les étapes 4 et 5 ont été relancées.
- Le parcours dans l'application a été fait par requêtes HTTP. L'aspect du champ date n'a pas été regardé dans un
  navigateur ; sa saisie au clavier l'est par T-09.16.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** au plan, AF a demandé de garder les tests existants intacts (date fixe
du 31/12/2099 dans le constructeur de test). Cela a fait apparaître les trois tests à compléter et le choix de l'option A.

**Reste à faire ou risque :**
- D-35 est un ajout au besoin, à confirmer par le client.
- Le bouton « Publier » reste proposé pour une offre dont la date est passée ; le serveur la refuse avec un message.
- Le champ date dépend de la langue d'Edge pour la saisie au clavier dans les tests.
- La présence d'Edge sur la machine de GitHub n'est toujours pas vérifiée.

**À retenir pour le prochain sprint :** un seul appel par lambda d'`assertThatThrownBy` ; lancer Edge avec `--lang` dès
qu'un test saisit une date.
