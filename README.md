# StageFlow Lite : contenu du dépôt

La branche principale contient l'approche B (la méthode), avec son code à la racine, et les éléments communs.

| Élément | Où |
|---|---|
| Approche B | racine, `sprints/`, `.claude/skills/etape/` ; version livrée : tag `methode/v1.0` |
| Documents de B | `projet.md`, `specification.md`, `donnees.md`, `architecture.md`, `validations.md` |
| Lancer et tester B, comptes de démonstration | `projet.md` § 4 et `donnees.md` § 6 |
| Approche A, deux exécutions du prompt unique | tags `oneshot/run-AF` (A1) et `oneshot/run-AQ` (A2) |
| Consignes, conversations et fiches de A | `experience-a/` |
| Cahier de recette et ses résultats | `recette.md` ; gelé aux tags `recette/v1` et `recette/v1.1` |
| Demande de changement | `changement.md` ; dans B : US-09 ; dans A : branches `changement/A1` et `changement/A2` |
| Mesures et comparaison | `comparaison/` |
| Journal | `AI_LOG.md` |

Pour lancer A1 ou A2 : `git checkout oneshot/run-AF` ou `git checkout oneshot/run-AQ`, puis `./mvnw spring-boot:run`.
