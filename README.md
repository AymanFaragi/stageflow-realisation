# StageFlow Lite : contenu du dépôt

| Dossier ou fichier | Contenu |
|---|---|
| `oneshots/` | **Approche A**, le prompt unique, envoyé deux fois |
| `oneshots/A1/`, `oneshots/A2/` | Code livré par chaque exécution (tags `oneshot/run-AF` et `oneshot/run-AQ`) |
| `oneshots/A1-changement/`, `oneshots/A2-changement/` | Les mêmes, après la demande de changement |
| `oneshots/experience-a/` | Consignes, conversations et fiches de A |
| `methode-B/` | **Approche B**, la méthode : code, documents, `sprints/`, `validations.md` et skill `.claude/skills/etape/` |
| `recette.md` | Cahier de recette et ses résultats ; gelé aux tags `recette/v1` et `recette/v1.1` |
| `changement.md` | Demande de changement |
| `comparaison/` | Mesures et comparaison |
| `AI_LOG.md` | Journal |

`methode-B/` contient la version après la demande de changement (US-09). La version livrée avant est au tag `methode/v1.0`.

Pour lancer une version : ouvrir son dossier, puis `./mvnw spring-boot:run`. Les comptes de démonstration sont dans
le `README.md` de chaque version de A, et dans `methode-B/projet.md` § 4 et `methode-B/donnees.md` § 6 pour B.
