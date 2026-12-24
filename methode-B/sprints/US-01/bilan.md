# US-01 – Bilan

**État :** terminée du côté de l'agent ; l'acceptation du binôme est notée dans `validations.md`.
**Temps :** début 21:45, fin 22:18 le 2026-12-16, soit 33 min, lecture du plan par le binôme comprise et relecture
du résultat non comprise.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | – | 64 / 0 / 0 (29 unitaires, 35 d'intégration) |
| Couverture de la logique métier | – | 96,8 % des lignes (122 sur 126) |
| Quality gate | – | passée |
| Bugs / vulnérabilités | – | 0 / 1 (faux positif probable) |
| Code smells / duplication | – | 0 / 0,0 % |

Première version analysée : SonarQube n'a pas encore de nouveau code représentatif, la gate passée prouve donc peu.

**Critères d'acceptation :** CA-01.1 réussi, CA-01.2 réussi, CA-01.3 réussi.

**Écarts avec le plan :**
- `ContenuOffre` ajouté : sans lui, le constructeur d'`Offre` aurait 8 paramètres.
- `messages.properties` contient les noms des rôles ; aucune saisie n'a encore de message de validation.
- `DonneesDeTest` renommée `JeuDeDonnees` après SonarQube, qui la prenait pour un test vide ; aucune vérification changée.
- L'analyse utilise le JDK 21 du projet : le Java 17 du cache SonarQube de ce poste est incomplet.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** aucun à ce stade.

**Reste à faire ou risque :**
- `java:S6437` (bloquant) prend le nom du champ `motDePasse` pour un mot de passe, dans `SecuriteConfig`. Le binôme
  décide de le marquer « faux positif » dans SonarQube.
- L'intégration continue n'a jamais tourné : elle attend un `push` du binôme.
- Le constructeur d'`Offre` avec statut est provisoire : US-02 et US-03 le remplacent.

**À retenir pour le prochain sprint :** une suite complète avec analyse dure environ 3 min ; une classe utilitaire de
test ne doit pas avoir un nom qui finit par `Test`.
