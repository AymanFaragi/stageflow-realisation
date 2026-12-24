# Grille de comparaison

Mesures du 2026-12-17 sur des copies des tags `oneshot/run-AF` (A1, `3650cb5`) et `methode/v1.0` de la seconde
exécution de la méthode (B, `cc7fe0b`, dossier `stageflow-methode`). Aucun des deux codes n'a été modifié. A2
(`oneshot/run-AQ`, `b9c2e8c`, par AQ) a été mesuré de la même façon le 2026-12-22 ; il a reçu le changement C-01 le 2026-12-22. La première exécution de B, archivée, n'est ni mesurée ici ni comprise dans ce dépôt.

| Indicateur | A1 | A2 | B |
|---|---|---|---|
| Scénarios de recette réussis (/16) | 16 | 16 | 16 |
| dont scénarios de droits d'accès (/3) | 3 | 3 | 3 |
| Démarrage en une commande | oui | oui (contrôlé par AQ) | oui |
| Bugs / vulnérabilités | 1 / 1 (faux positif) | 1 / 1 (faux positif) | 0 / 1 (faux positif) |
| Code smells / duplication | 8 / 0 % | 22 / 0 % (14 dans les tests ; 7 S6809 sans effet, 1 S1192) | 3 / 0 % (tous dans les tests de bout en bout : 1 faux positif, 2 noms de classe en `E2E`) |
| Couverture des tests (%) | 93,8 | 96,0 | 99,4 |
| Couches séparées / cycles entre paquets | oui, avec 1 accès direct de `web` à un dépôt / 0 | oui / 0 | oui, contrôlées par ArchUnit (AR-01 à AR-09) / 0 |
| Durée écoulée | 20 min d'exécution | 22 min d'exécution | 5 h 21 (somme des étapes, attentes comprises, nuit exclue) |
| Heures de travail (estimées par AF) | environ 25 min | environ 20 min (donné par AF pour AQ) | environ 5 h 30 |
| Messages à l'agent | 1 | 1 | 42 (sans les `/clear`) |
| Requêtes consommées | 49 | 48 (fiche d'AQ) | 396 |
| Résultats mis À REPRENDRE | -- | -- | 1 |
| Changement : durée de travail de l'agent | 9 min (63 min écoulées, dont 54 min d'arrêt sur la limite d'utilisation) | 7 min (sans arrêt) | 76 min (dont environ 5 min SonarQube arrêté) |
| Changement : messages / requêtes | 1 / 34 | 1 / 26 | 8 / 128 |
| Changement : nouveaux scénarios R-C01 réussis (/4) | 4 | 4 | 4 |
| Changement : scénarios cassés (/16) | 0 | 0 | 0 |

Autres mesures : 96 tests pour A1, 127 pour A2 et 391 pour B, tous réussis ; 2 073, 2 100 et 2 531 lignes de code.

## Comment les mesures ont été faites

- **Recette :** `recette.py` joue les 16 scénarios gelés par requêtes HTTP, avec les mêmes vérifications pour A1
  et B. Seuls les adresses, les noms de champs et les comptes changent (variante `C` du script, son nom d'origine). L'application est
  relancée avant chaque scénario. Détail dans `resultats-A1.txt` et `resultats-B.txt`.
- **Contrôle du script :** en désactivant l'acceptation d'un stage et en remplaçant l'intrus par le propriétaire,
  R-EF08-01, R-EF08-02 et R-EF02-01 échouent bien sur A1 et sur la première exécution de B. Ce contrôle n'a pas été
  refait sur la seconde.
- **SonarQube 10.6 :** projets neufs `comparaison-A` et `comparaison-C` (ce dernier contient B), même scanner, mêmes réglages, sur une copie
  propre de chaque tag. Les deux passent la quality gate, mais c'est une première analyse : elle n'a pas de code
  antérieur à comparer et ne départage pas A1 et B.
- **Requêtes :** réponses distinctes du modèle dans les journaux de session, comptées de la même façon.
  B : toutes les sessions de l'agent B. La préparation, la relecture assistée et les mesures ne sont pas comptées.
- **Messages :** relevés dans les journaux de session : 13 commandes, 12 `VALIDÉ`, 3 `VALIDÉ AVEC MODIFICATIONS`,
  13 `ACCEPTÉ`, 1 `À REPRENDRE`.

- **A2 :** variante `A2` de `recette.py`, projet SonarQube neuf `comparaison-A2`, même scanner et mêmes réglages que A1
  (seul ajout : `sonar.scanner.skipJreProvisioning`, qui ne change pas l'analyse). Détail dans `resultats-A2.txt`.
  Les S6809 visent des appels internes déjà couverts par la transaction de la classe.

## Limites à déclarer

- La recette a été écrite par le groupe qui réalise B, et le script a été généré par une IA.
- B a été corrigé pendant sa réalisation, jamais après la recette. A1 n'a eu aucune correction, selon le protocole.
- AF a envoyé lui-même chaque message de B. Avant chaque décision, une seconde session de Claude relançait les tests
  dans une copie neuve, lisait SonarQube et proposait la réponse. Son coût n'est pas dans les 396 requêtes.
- AF a piloté et validé seul toutes les étapes de B, alors que le groupe compte quatre membres.
- B est la seconde exécution de la méthode ; le skill reprend les réglages décidés pendant la première.
- Quatre alertes SonarQube de B ont été tranchées à la main pendant les sprints (S6437 et S2699 en faux positif,
  deux S3577 acceptés). Dans le projet neuf de comparaison, elles réapparaissent si elles ne sont pas marquées.
- Claude Code 2.1.318 pour A1 et 2.1.350 pour B, avec le même modèle.
- A1 écrit le mot de passe de démonstration en clair dans `README.md` et deux classes de tests. B le tire au
  hasard au démarrage.

## Demande de changement C-01 (recette/v1.1)

- **A1 :** copie `stageflow-oneshot-AF-C01`, branche `changement/C-01`, un seul message (`oneshots/experience-a/consigne-changement.txt`).
  Détail dans `oneshots/experience-a/fiche-changement-AF.md`. Code commité par AF tel que produit par l'agent : `7cd2e02`.
- **A2 :** copie `stageflow-oneshot-AQ-C01`, branche `changement/C-01`, même message, même protocole. Détail dans
  `oneshots/experience-a/fiche-changement-AQ.md`. Code commité par AQ tel que produit par l'agent : `cc46dd4` (127 → 150 tests).
  Tests (150) et recette (20 / 20) relancés aussi sur le poste d'AF, avec les mêmes résultats.
- **B :** `/etape changement`, puis US-09 ; commits `888a677`, `6f026a6`, `f567709`. Détail dans `suivi-methode-B.md`.
- **Recette :** `recette.py` avec `CHG=1` remplit la date limite (aujourd'hui + 30 jours) à chaque création d'offre,
  de la même façon pour A1, A2 et B, et joue les 4 scénarios R-C01. Seule adaptation des 16 scénarios d'origine.
  Résultats dans `resultats-A1-C01.txt`, `resultats-A2-C01.txt` et `resultats-B-C01.txt` : 20 / 20 pour les trois.
- **Contrôle :** sur B avant le changement (`methode/v1.0`), les 4 scénarios R-C01 échouent.
