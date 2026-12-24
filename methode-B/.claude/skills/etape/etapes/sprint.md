# Étape `US-xx` : un sprint

**Lire :** dans `specification.md`, seulement cette story et celles dont elle dépend ; `projet.md`,
`donnees.md`, `architecture.md` ; le code et les tests concernés ; le bilan du sprint précédent.

**Départ :** le sprint suit l'ordre de `specification.md`, les stories dont il dépend sont finies et
toute la suite de tests passe. Sinon, dis-le et arrête-toi.

## Deux arrêts par sprint

**Décision du binôme (13/12/2026) :** les six étapes sont toutes réalisées, dans l'ordre, mais elles
sont regroupées en un seul cycle de `SKILL.md`. Cela s'écarte du rythme prévu par `AGENTS.md`, avec
deux validations par étape ; l'écart est assumé et noté dans le bilan.

1. **Avant : un seul plan.** Présente ensemble le plan d'implémentation (étape 1) et le plan de tests
   (étape 2), de façon courte : choix, droits, liste des tests, questions. Arrête-toi.
   Dans `validations.md` : « US-xx, plans d'implémentation et de tests ».
2. **Après `VALIDÉ` : tout le reste d'une traite.** Écris `plan.md` et `tests.md`, puis enchaîne les
   étapes 3 à 6 sans t'arrêter. Arrête-toi ensuite avec un seul résultat pour toute la story.
   Dans `validations.md` : « US-xx, story complète ».

Entre ces deux arrêts, corrige toi-même un échec de test ou un problème SonarQube. Arrête-toi
seulement si : le plan validé se révèle faux ; un test prévu doit changer ; une décision acceptée ou
un document de référence est en cause ; un outil ou un accès manque.

Fais deux commits après `ACCEPTÉ` : les plans et les tests, puis le code et le bilan.

## 1. Plan d'implémentation → `sprints/US-xx/plan.md`
- L'heure de début du sprint.
- Pour chaque critère d'acceptation : ce qui change, couche par couche.
- Règles de gestion, décisions `D-xx`, droits et transitions concernés.
- Dépendances ajoutées, risques, ordre de travail, et ce qui n'est pas fait.

Premier sprint seulement : le squelette du projet, Maven Wrapper, la couverture JaCoCo, le test
ArchUnit, la configuration SonarQube, les données de démonstration utiles. Essaie toutes les
commandes marquées « à vérifier » dans `projet.md`, et prévois sa mise à jour. Le squelette, sans
aucune logique métier, est créé avec `plan.md` dans cette étape ; tout le reste attend l'étape 3.

## 2. Plan de tests → `sprints/US-xx/tests.md`
Suis `modeles/tests.md`.
- Unitaires : règles métier, limites, transitions permises et interdites.
- Intégration (MockMvc) : contrôleurs, sécurité, validation, base de données.
- Bout en bout (Playwright) : seulement si la story termine un des deux parcours principaux.

Contrôles : chaque critère a au moins un test ; chaque action protégée est essayée sans connexion,
avec un mauvais rôle et sur la ressource d'un autre ; chaque limite est testée juste avant et juste
après.

## 3. Tests, puis code
1. Écris les tests du plan. Lance-les et montre qu'ils échouent pour la bonne raison ; une classe
   qui n'existe pas encore en est une.
2. Écris le code le plus simple qui les fait passer, en respectant les règles `AR-xx`.
3. Relis tout le diff avec `controles-code.md` de ce skill et corrige.

Un test déjà écrit ne se modifie pas pour passer. S'il est faux, montre pourquoi et attends une
décision. Garde les résultats des lancements avant et après le code pour le résultat final.

## 4. Exécution des tests
Lance toute la suite depuis un état propre (`clean verify`), avec les anciens tests et ArchUnit.
Donne les nombres exacts (lancés, échoués, ignorés) et la couverture de la logique métier. Démarre
aussi l'application avec la commande de `projet.md`, parcours la story dans l'interface, puis
arrête-la.

## 5. Analyse SonarQube
- Vérifie que `SONAR_HOST_URL` et `SONAR_TOKEN` existent, sans afficher le jeton, et que le serveur
  répond. Sinon, donne la marche à suivre au binôme et arrête-toi.
- Lance l'analyse avec la couverture, `sonar.projectVersion=US-xx` pour distinguer le nouveau code
  de chaque sprint, et `sonar.qualitygate.wait=true`.
- Rapporte l'état de la quality gate, puis bugs, vulnérabilités, points de sécurité à revoir, code
  smells, duplication et couverture, sur le nouveau code et au total. À la première analyse, il
  n'existe pas encore de nouveau code : donne les valeurs totales et dis-le.
- Un problème réel se corrige dans le code ; les étapes 4 et 5 sont ensuite relancées. Ne désactive aucune règle et n'exclus aucun fichier sans décision du binôme.

## 6. Bilan → `sprints/US-xx/bilan.md`
Suis `modeles/bilan.md`, une demi-page. Les défauts trouvés viennent de `validations.md`, les mesures
des étapes 4 et 5.

## Story terminée
La story est acceptée, tous les tests et ArchUnit passent, la quality gate passe sur le nouveau code.
Si un point manque, dis-le clairement : la story est livrée en l'état et le bilan explique l'écart.
