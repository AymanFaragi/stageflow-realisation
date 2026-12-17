# US-05 – Bilan

**État :** terminée et acceptée par AF.
**Temps :** début 10:32, fin 11:08 le 2026-12-17, soit 36 min. La lecture du plan par le binôme est comprise, la
relecture du résultat ne l'est pas.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | 58 ajoutés | 312 / 0 / 0 (134 unitaires, 177 d'intégration, 1 de bout en bout) |
| Couverture de la logique métier | – | 100 % des lignes (440 sur 440) |
| Quality gate | passée au 2e passage | passée |
| Bugs / vulnérabilités | 0 / 0 | 0 / 0 |
| Code smells / duplication | 0 / 0,0 % | 0 (1 accepté dans US-03) / 0,0 % |

Couverture SonarQube : 100 % sur le nouveau code, 99,4 % au total. Aucun point de sécurité à revoir.

**Critères d'acceptation :** CA-05.1 réussi, CA-05.2 réussi, CA-05.3 réussi.

**Verrou de la candidature :** avec H2, deux décisions simultanées passent l'une après l'autre. La seconde relit le
statut et reçoit un message (T-05.12).

**Écarts avec le plan :**
- Avant le code, les nouveaux tests échouaient à la compilation, faute de classes et de méthodes. Une erreur de type
  dans `CandidatureEntrepriseServiceTest` a été corrigée avant le premier lancement : un `Executable` de JUnit au lieu
  d'un `ThrowingCallable` d'AssertJ. L'assertion est restée la même.
- Le tableau d'historique d'une candidature est devenu le fragment `candidatures/historique.html`, commun à
  l'étudiant et au tuteur, pour ne pas le dupliquer.
- `SocleTraitement` a été ajouté : il regroupe les gestes communs aux trois classes d'intégration.
- Premier passage SonarQube refusé : 6 littéraux répétés (S1192) dans les données de démonstration, remplacés par des
  constantes.
- T-04.18 a été mis à jour pour les quatre candidatures de démonstration qui avancent (décision du binôme, choix B).
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** aucun.

**Reste à faire ou risque :**
- US-06 : acceptation, effets automatiques (D-07, D-08), colonne `automatique`, nom masqué d'un autre étudiant dans
  l'historique (D-14). Le fragment d'historique est alors partagé : le masquage se fera dans `application`.
- Données de démonstration encore attendues : le retrait de Hugo sur O4 (US-07) ; Noé et Hugo sur O6 (US-06).
- Le focus visible des nouveaux boutons n'a pas été vérifié dans un navigateur : le parcours a été fait par requêtes
  HTTP. Les boutons reprennent le style existant.
- La présence d'Edge sur la machine de GitHub n'est toujours pas vérifiée.

**À retenir pour le prochain sprint :** `SocleTraitement.candidatureDans` atteint en étude, retenue et refusée par les
vraies actions. US-06 pourra s'en servir pour l'acceptation.
