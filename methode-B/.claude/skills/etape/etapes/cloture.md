# Étape `cloture` : la livraison

**Départ :** chaque sprint prévu est fini, ou son abandon est décidé par le binôme.

**Lire :** `besoin.md`, les quatre documents de référence, les bilans.

## Dans le plan
Les contrôles à lancer, le contenu du `README.md`, et les écarts déjà connus.

## Travail
1. **Couverture du besoin.** Pour chaque exigence et chaque règle : la story, le test qui la prouve,
   l'état réel. Vérifie dans le code et les tests, pas seulement dans les documents.
2. **Droits d'accès.** Liste toutes les routes et vérifie pour chacune : rôle exigé, contrôle de la
   ressource, test de refus.
3. **`README.md`.** Prérequis, lancement en une commande, tests, analyse, accès de démonstration
   selon la décision prise dans `projet.md`, limites connues.
4. **Essai sur un poste propre.** Clone le dépôt dans un nouveau dossier temporaire, suis le
   `README.md` à la lettre, démarre l'application, connecte-toi avec chaque rôle, puis supprime
   seulement ce clone.
5. **Suite complète et analyse SonarQube** sur la version finale.
6. **Secrets et données.** Cherche mots de passe, jetons et données réelles dans les fichiers et
   dans l'historique Git. Ne les affiche pas : donne leur emplacement.
7. **Cohérence.** Documents conformes au code ; code mort, TODO et dépendances inutiles.

Un défaut trouvé ici n'est pas corrigé en passant : rapporte-le, et propose une `correction`.

## Après `ACCEPTÉ`
Fais le commit, vérifie que le dépôt est propre, puis crée le tag `methode/v1.0`.
