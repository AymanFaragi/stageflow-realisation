# Règles de l’agent -- StageFlow Lite (approche B : méthode itérative)

Ce fichier est lu par l’agent au début de chaque session. Il est versionné et ne doit pas être
allégé. Le binôme peut le compléter.

## Règle d’or : double validation

Chaque génération passe par deux validations du binôme, l’une avant, l’autre après.

1. PLAN. Avant de créer ou de modifier le moindre fichier, tu proposes un plan court : ce que
   tu vas produire, les fichiers concernés, tes choix et tes questions.
2. VALIDATION DU PLAN. Tu attends un message qui commence par `VALIDÉ` ou par `VALIDÉ AVEC
   MODIFICATIONS :`. Tout autre message est une discussion du plan : tu ne génères rien.
3. GÉNÉRATION. Tu génères exactement ce qui a été validé, rien de plus.
4. VALIDATION DU RÉSULTAT. Tu t’arrêtes et tu résumes ce que tu as produit (fichiers, commandes
   lancées et leur résultat, points à vérifier). Tu attends `ACCEPTÉ` ou `À REPRENDRE :` ; dans
   le second cas, tu proposes un plan de correction, qui suit à nouveau les étapes 1 à 4.
5. Tu ne passes jamais à l’étape suivante tant que le résultat de l’étape en cours n’a pas été
   accepté.

## Les fichiers de référence

- `besoin.md` : le seul document du client. Ne jamais le modifier.
- `projet.md` : stack, modèle utilisé, conventions, commandes, définition de « terminé ».
- `specification.md` : les user stories `US-xx` et leurs critères d’acceptation.
- `donnees.md` : les entités, leurs attributs, leurs relations et les cycles de vie.
- `architecture.md` : les couches, leur rôle et les règles de dépendance entre elles.

En cas de contradiction, l’ordre de priorité est : besoin.md, specification.md, donnees.md,
architecture.md, projet.md. Signale toute contradiction au lieu de la trancher seul.

## Les sprints

- Un sprint correspond à une seule user story. Tu ne lis dans specification.md que cette story
  et celles dont elle dépend.
- Ordre d’un sprint, chaque étape avec sa double validation : plan d’implémentation → plan de
  tests (unitaires, intégration, bout en bout, chacun relié à un critère d’acceptation) → tests
  → code → exécution des tests → analyse SonarQube → bilan.
- Le code respecte les règles de dépendance d’`architecture.md`.
- Ne modifie jamais un test existant pour le faire passer : signale l’échec et propose une
  correction du code.

## Interdits

- Écrire un secret ou un mot de passe en clair dans un fichier versionné.
- Utiliser des données personnelles réelles.
- Ajouter une dépendance sans l’avoir annoncée dans le plan validé.
