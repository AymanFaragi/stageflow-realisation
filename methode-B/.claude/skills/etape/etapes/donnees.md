# Étape `donnees` → `donnees.md`

**Lire :** `besoin.md`, `projet.md`, `specification.md`.

## Dans le plan
Les entités, leurs relations, les choix discutables (énumération ou table, donnée stockée ou
calculée, historique) et les données de démonstration prévues.

## Contenu
1. Entités : attributs, types, obligatoire ou non, longueurs, unicité, valeurs permises.
2. Relations et cardinalités, avec un diagramme Mermaid.
3. Cycles de vie : un tableau par entité à états (de, vers, acteur, condition, effets sur les autres
   données, historique).
4. Invariants : ce qui doit toujours être vrai, et ce qui le garantit (contrainte en base, règle
   métier, verrou).
5. Indicateurs calculés : formule exacte, et valeur quand il n'y a aucune donnée.
6. Données de démonstration fictives.

## Contrôles
- Chaque critère d'acceptation peut s'exprimer avec ces données.
- Les cycles de vie correspondent au besoin et aux décisions `D-xx` ; toute transition absente du
  tableau est interdite.
- Chaque limite et chaque unicité reste garantie si deux requêtes arrivent en même temps.
- Les données de démonstration couvrent chaque rôle, chaque état utile, et permettent de constater
  un refus d'accès.
- Aucune donnée personnelle réelle, aucun mot de passe en clair.
