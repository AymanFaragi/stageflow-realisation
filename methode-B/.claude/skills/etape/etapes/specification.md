# Étape `specification` → `specification.md`

**Lire :** `besoin.md`, `projet.md`, et le modèle `modeles/story.md` de ce skill.

## Dans le plan
La liste des stories (titre, exigences couvertes, priorité, dépendances), l'ordre des sprints et ce
que tu as hésité à regrouper ou à séparer. Pas encore les critères complets.

## Contenu
1. 6 à 8 stories `US-xx`, selon le modèle, chacune avec 2 ou 3 critères d'acceptation. S'il en
   faut plus, la story est trop grande, ou le détail relève du plan de tests.
2. Une matrice exigences et règles de gestion → stories et critères.
3. L'ordre des sprints, avec sa raison. Les stories Must d'abord ; la première met en place le socle
   tout en livrant quelque chose d'utilisable.
4. Les deux parcours principaux à tester de bout en bout.
5. La façon dont chaque exigence non fonctionnelle sera vérifiée.

## Contrôles
- Chaque exigence fonctionnelle et chaque règle de gestion a au moins un critère.
- Chaque limite, chaque droit d'accès et chaque refus important apparaît dans un critère.
- Un critère décrit un seul comportement observable, avec des valeurs concrètes, sans parler d'écran
  ni de technique.
- Chaque décision `D-xx` qui change un comportement est reprise dans un critère.
- Aucune story ne dépend d'une story placée après elle ; chacune tient en 3 heures.
- Rien qui soit hors du périmètre du besoin.
