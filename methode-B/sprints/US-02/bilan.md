# US-02 – Bilan

**État :** terminée du côté de l'agent ; l'acceptation du binôme est notée dans `validations.md`.
**Temps :** début 22:27, fin 23:03 le 2026-12-16, soit 36 min, lecture du plan par le binôme comprise et relecture
du résultat non comprise.

| Mesure | Nouveau code | Total |
|---|---|---|
| Tests (lancés / échoués / ignorés) | 75 ajoutés | 139 / 0 / 0 (53 unitaires, 86 d'intégration) |
| Couverture de la logique métier | – | 100 % des lignes (232 sur 232) |
| Quality gate | passée | passée |
| Bugs / vulnérabilités | 0 / 0 | 0 / 0 |
| Code smells / duplication | 0 / 0,0 % | 0 / 0,0 % |

Couverture SonarQube : 98,8 % sur le nouveau code, 98,9 % au total. La première analyse a échoué sur 2 code smells,
corrigés ensuite.

**Critères d'acceptation :** CA-02.1 réussi, CA-02.2 réussi, CA-02.3 réussi.

**Écarts avec le plan :**
- `offres/contenu.html` ajouté : c'est la partie commune annoncée, qui demandait son propre fichier.
- Test ajouté à T-02.10 : un texte fait d'espaces typographiques provoquait une erreur 500 au lieu d'un message.
- Après SonarQube, T-02.16 attend les requêtes avec un délai borné au lieu d'un `sleep` ; il vérifie toujours
  qu'elles sont bloquées.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.

**Défauts trouvés par la double validation :** aucun à ce stade.

**Reste à faire ou risque :**
- Les offres de démonstration publiées ou pourvue n'ont pas d'historique avant US-03 et US-06.
- Le message d'un verrou tenu trop longtemps s'affiche sur l'accueil. Un étudiant y est redirigé vers `/offres` et ne
  le verrait pas : à traiter dans US-04, sa première action d'écriture.
- Le test du verrou d'H2 porte sur une seule ligne ; les verrous multiples restent à éprouver dans US-04 et US-06.

**À retenir pour le prochain sprint :** US-03 ajoute la colonne `motif` et Playwright, déjà essayé ici hors du dépôt.
Arrêter `spring-boot:run` en tâche de fond laisse le processus Java actif : vérifier le port 8080.
