# Étapes `correction` et `changement`

- `correction` : l'application ne respecte pas un document accepté.
- `changement` : le client demande autre chose que ce qui est écrit.

Si la demande est dans l'autre cas, dis-le. Si le texte de la demande manque, demande-le.

**Départ :** le document ou le code visé est déjà accepté, et aucune autre étape n'est en cours. Une
erreur dans un document de référence se corrige dès qu'elle est connue, même avant le premier sprint.

## Dans le plan
1. La demande, reprise mot pour mot, et tes questions.
2. `correction` : reproduis d'abord le défaut et donne sa cause réelle, pas seulement le symptôme.
   Cherche le même défaut ailleurs.
   `changement` : l'analyse d'impact sur les exigences, stories, données existantes, droits, écrans
   et tests.
3. Les documents et le code à modifier, et les tests à ajouter.
4. Les tests existants dont le résultat attendu change à cause de la demande, un par un, avec la
   raison. Seuls ceux-là peuvent être modifiés, après validation.

## Travail
- `besoin.md` ne change pas. Un changement est consigné dans `projet.md` (`C-xx`, date, texte exact) ;
  pour ce qu'il modifie, il remplace le besoin d'origine.
- Mets d'abord à jour les documents concernés, dans un premier cycle.
- Un document modifié respecte toujours son fichier d'étape (contenu et contrôles) : ouvre-le.
- `correction` d'un document seul : ce cycle suffit, puis signale les documents suivants à revoir.
- `correction` du code : un second cycle couvre le test qui reproduit le défaut, le code, la suite complète
  et l'analyse SonarQube.
- `changement` : il devient une nouvelle story `US-xx`. Réalise-la avec `etapes/sprint.md`.

## Contrôles
- Tous les tests non concernés passent sans avoir été modifiés.
- Le comportement qui ne devait pas changer est vérifié dans l'application.
- Le résultat donne la durée, les fichiers modifiés et les tests cassés en cours de route.

Ne déplace pas le tag `methode/v1.0`.
