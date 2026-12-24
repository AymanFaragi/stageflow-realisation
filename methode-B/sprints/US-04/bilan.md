# US-04 – Bilan

**État :** terminée et acceptée par AF.
**Temps :** début 00:00, fin 00:22 le 2026-12-17, soit 22 min, lecture du plan par le binôme comprise et relecture
du résultat non comprise.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | 66 ajoutés | 254 / 0 / 0 (99 unitaires, 154 d'intégration, 1 de bout en bout) |
| Couverture de la logique métier | – | 100 % des lignes (391 sur 391) |
| Quality gate | passée au 2e passage | passée |
| Bugs / vulnérabilités | 0 / 0 | 0 / 0 |
| Code smells / duplication | 0 / 0,0 % | 0 (1 accepté dans US-03) / 0,0 % |

Couverture SonarQube : 99,7 % sur le nouveau code, 99,4 % au total. Aucun point de sécurité à revoir.

**Critères d'acceptation :** CA-04.1 réussi, CA-04.2 réussi, CA-04.3 réussi.

**Verrous d'H2 :** deux verrous successifs (étudiant, puis offre) fonctionnent. Sans le verrou de l'étudiant, trois
tests échouent : ils détectent bien son absence.

**Écarts avec le plan :**
- Premier passage SonarQube refusé : 3 titres d'offres répétés (S1192) dans les données de démonstration, devenus des
  constantes.
- `SocleCandidature` ajouté : gestes communs aux deux classes de tests de l'étudiant.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** aucun.

**Reste à faire ou risque :**
- Les candidatures de démonstration sont toutes soumises et O6 n'en a aucune : US-05 à US-07 complètent.
- US-06 doit bloquer l'envoi après un stage accepté (CA-06.3), ajouter la colonne `automatique` et masquer le nom d'un
  autre étudiant dans l'historique (D-14).
- Le message pour un doublon refusé par la base vaut pour toute violation de contrainte ; le détail est au journal.
- Edge sur la machine de GitHub n'est toujours pas vérifié.

**À retenir pour le prochain sprint :** `JeuDeDonnees.candidature` écrit les statuts directement ; US-05 pourra
passer par les vraies actions.
