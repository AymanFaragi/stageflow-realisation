# Étape `architecture` → `architecture.md`

**Lire :** `besoin.md`, `projet.md`, `specification.md`, `donnees.md`.

## Dans le plan
Le découpage en paquets, les règles de dépendance, la place de la sécurité et les choix discutables.

## Contenu
1. Les couches, leur rôle, leur paquet, ce qu'elles contiennent et ce qui leur est interdit :
   - **web** : contrôleurs, formulaires et vues ;
   - **application** : services, contrôle des droits, transactions ;
   - **domaine** : entités et règles métier ;
   - **persistance** : dépôts.
   Précise aussi la langue des noms de paquets et de classes, la place des annotations JPA et des
   interfaces de dépôts, et la façon dont les tables sont créées.
2. Les règles de dépendance, numérotées `AR-xx`, avec celles qui deviennent des tests ArchUnit.
3. La sécurité : authentification, droits par rôle et par ressource, réponse à un accès refusé.
4. Validation des entrées, gestion des erreurs, messages, transactions et accès simultanés.
5. L'organisation des tests : emplacement, nommage, données, outils par type de test. Comment les
   tests de bout en bout sont lancés, et s'ils font partie de la commande de test habituelle.
6. L'intégration continue : avec ou sans, et pourquoi. Question à poser au binôme.
7. Le parcours d'une requête à travers les couches, sur un exemple.

## Contrôles
- Au moins une règle `AR-xx` est assez précise pour devenir un test ArchUnit au premier sprint.
- Aucun cycle entre paquets.
- Chaque règle de gestion a une seule couche responsable ; aucune n'est placée dans une vue.
- Les droits sont vérifiés côté serveur à chaque requête, y compris sur l'identifiant de la
  ressource demandée.
- Pas de couche, d'interface ou d'outil sans utilité pour une story.
