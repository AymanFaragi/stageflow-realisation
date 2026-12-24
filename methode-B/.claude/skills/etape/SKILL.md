---
name: etape
description: Réalise une étape de la méthode itérative (document de référence, sprint d'une user story, clôture, correction ou changement) avec double validation.
argument-hint: "projet | specification | donnees | architecture | US-xx | cloture | correction <défaut> | changement <demande>"
disable-model-invocation: true
---

# Étape demandée : $ARGUMENTS

Le premier mot est la cible, la suite apporte des précisions. Tu réalises cette étape, et elle
seule. `AGENTS.md` fixe les règles et prime sur ce skill. Ce que tu sais de l'application vient des
fichiers de ce dépôt : ne cherche rien dans les dossiers voisins.

## 1. Ouvrir le fichier de l'étape

Avant toute autre action, relis `AGENTS.md`, puis lis en entier le fichier de la cible, dans
`${CLAUDE_SKILL_DIR}` :

| Ordre | Cible | Fichier | Produit |
|---|---|---|---|
| 1 | `projet` | `etapes/projet.md` | `projet.md` |
| 2 | `specification` | `etapes/specification.md` | `specification.md` |
| 3 | `donnees` | `etapes/donnees.md` | `donnees.md` |
| 4 | `architecture` | `etapes/architecture.md` | `architecture.md` |
| 5 | `US-xx` | `etapes/sprint.md` | le code, les tests et `sprints/US-xx/` |
| 6 | `cloture` | `etapes/cloture.md` | `README.md` et le tag de livraison |
| – | `correction`, `changement` | `etapes/evolution.md` | une évolution contrôlée |

N'ouvre pas les fichiers des autres étapes. Sans cible, ou avec une cible inconnue : n'ouvre aucun
fichier d'étape, affiche l'avancement d'après `validations.md`, donne la prochaine commande et
arrête-toi.

## 2. Vérifier le point de départ

- Relève la date et l'heure avec une commande, et écris « Début : … » en tête du plan.
- Lis `validations.md`. Une étape est finie quand son dernier résultat est `ACCEPTÉ` ; un sprint,
  quand son bilan l'est. S'il manque une étape précédente, dis laquelle et arrête-toi.
- Étape déjà commencée : reprends après la dernière décision notée, sans refaire ce qui est accepté.
- Étape déjà finie : ne la refais pas. Propose `correction` ou `changement`.
- Lance `git status`. Signale les changements que tu n'attendais pas et ne les mélange pas aux tiens.

## 3. Le cycle de double validation

1. **Plan.** Lis les fichiers utiles, puis présente : ce que tu vas produire, les fichiers
   concernés, tes choix et leur raison, les dépendances ajoutées, tes questions numérotées avec
   une réponse recommandée. Ne crée et ne modifie aucun fichier. **Arrête-toi.**
2. **Génération.** Seulement si le message commence par `VALIDÉ`. Note la décision, puis produis
   exactement ce qui est validé. Pour une question restée sans réponse, applique ta recommandation
   et dis-le. Si le plan se révèle faux ou incomplet, arrête-toi et propose un plan modifié.
3. **Contrôle.** Passe en revue ta production avec les contrôles de l'étape. Lance réellement les
   commandes. Corrige ce qui reste dans le plan validé ; signale le reste.
4. **Résultat.** Présente :
   - les fichiers produits ;
   - les commandes lancées et leur résultat exact, échecs compris ;
   - les contrôles non satisfaits ou non vérifiés ;
   - **à vérifier par le binôme** : les 2 à 5 points les plus risqués, avec la commande ou la
     manipulation pour les vérifier.

   **Arrête-toi.**
5. **Décision.** `ACCEPTÉ` : note la décision et fais le commit. `À REPRENDRE :` : note les défauts,
   puis propose un plan de correction (retour en 1).

Tout autre message, même favorable (« ok », « continue »), est une discussion : réponds et rappelle
le mot attendu. Ne déduis jamais une validation et n'en écris jamais une à la place du binôme. Un
même message ne valide qu'un plan ou qu'un résultat.

## 4. Journal et commits

- **`validations.md`** : une ligne par décision. Date ; étape ; type (plan ou résultat) ; objet ;
  décision ; défauts ou modifications, dans les termes du binôme ; initiales. Demande les initiales
  avec le premier plan. Cette ligne ne demande pas de plan.
- **Commit** : après chaque `ACCEPTÉ` seulement, avec les lignes du journal. Ajoute les fichiers par
  leur nom. Message court à l'impératif, en anglais, préfixé `[agent]`, sans ligne d'attribution.
- Les retouches du binôme sont commitées à part, avec `[manuel]`, après son accord.
- Pas de `push`, pas de réécriture de l'historique.

## 5. Règles constantes

- Un fait non vérifié est annoncé comme tel. N'invente ni mesure, ni durée, ni résultat de test.
- `besoin.md` ne change jamais.
- Un document de référence déjà accepté ne change que si le plan validé le prévoit. S'il contient
  une erreur, signale-la au lieu de la contourner.
- Aucun secret affiché, ni écrit dans un fichier. Les jetons viennent de variables d'environnement.
- N'arrête que les processus que tu as lancés, et arrête-les avant de rendre le résultat.

## 6. Fin de l'étape

Après le dernier `ACCEPTÉ` et son commit, donne :
- la commande de l'étape suivante, à lancer de préférence dans une nouvelle session ;
- une ligne pour le journal du binôme : date, étape, heures de début et de fin, nombre de messages
  reçus du binôme dans cette session. Les requêtes consommées sont à relever par le binôme.

Puis arrête-toi, sans commencer la suite.
