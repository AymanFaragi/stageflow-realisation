# Étape `projet` → `projet.md`

**Lire :** `besoin.md`, en entier.

## Dans le plan
Analyse le besoin ligne par ligne et liste les ambiguïtés, oublis et contradictions : référence,
question, options, recommandation et raison. Cherche en particulier :
- les états et transitions : retours en arrière, modification après validation, fin de vie ;
- les mots non définis (« actif », « disponible », « taux ») et les bases de calcul ;
- les limites : combien, à partir de quand, que se passe-t-il au-delà ;
- les effets automatiques d'une action sur les autres données ;
- les droits non écrits : qui lit, qui modifie, que voit un utilisateur non autorisé ;
- les actions simultanées de deux utilisateurs ;
- la façon de communiquer les accès de démonstration sans mot de passe en clair dans le dépôt, tout en
  gardant un démarrage en une seule commande, sans réglage préalable.

Classe-les : d'abord celles qui changent le modèle ou les droits, ensuite les détails.

## Contenu
1. Stack et versions exactes. Vérifie que chaque version existe et qu'elles sont compatibles, au lieu
   de te fier à ta mémoire. Si un accès te manque pour le faire, demande-le dans le plan. Indique le
   JDK réellement utilisé.
2. Assistant et modèle utilisés, avec leur version.
3. Conventions : langue du code et de l'interface, nommage, format, messages d'erreur, Git.
4. Commandes exactes : lancer, tester, mesurer la couverture, analyser.
5. Définition de « terminé » pour une story : chaque étape acceptée, tous les tests et la règle
   ArchUnit réussis, quality gate SonarQube passée sur le nouveau code, sans exception prévue
   d'avance.
6. Décisions sur les ambiguïtés : `D-xx`, référence, décision, origine (réponse du client ou
   interprétation du binôme).

## Contrôles
- Chaque contrainte technique et chaque exigence non fonctionnelle du besoin est reprise.
- Chaque question a sa décision, et aucune ne contredit le besoin sans le dire.
- Les commandes impossibles à essayer à ce stade sont marquées « à vérifier au premier sprint ».
- L'adresse et le jeton SonarQube viennent de `SONAR_HOST_URL` et `SONAR_TOKEN`.
- Deux pages environ.
