# Contrôles du code

À passer sur tout le diff avant de rendre un résultat. Ne rapporte que les points non satisfaits ou
non vérifiés.

**Droits**
- Chaque route exige un rôle ; ce qui n'est pas prévu est refusé par défaut.
- Chaque identifiant reçu est vérifié : la ressource appartient bien à l'utilisateur ou à son
  périmètre, en lecture comme en écriture.
- L'utilisateur vient de la session, jamais d'un champ du formulaire.
- Les listes, recherches et compteurs sont filtrés eux aussi.
- Un refus ne révèle pas d'information sur la ressource.

**Entrées et sécurité**
- Toute entrée est validée côté serveur : présence, longueur, valeurs permises.
- Les formulaires n'acceptent que les champs prévus ; aucune entité n'est liée directement.
- Protection CSRF active ; toute modification passe par POST ; les vues échappent le texte saisi.
- Mots de passe hachés ; aucun secret dans le code, les tests, la configuration ou les journaux.
- Console de base de données et pages techniques fermées.

**Métier**
- Les règles sont dans le domaine ou l'application, pas dans un contrôleur ni une vue.
- Les transitions interdites sont refusées, même par une requête envoyée à la main.
- Une action à plusieurs effets se fait dans une seule transaction.
- Les limites tiennent avec deux requêtes simultanées ou un double clic.
- Chaque historique exigé est écrit dans la même transaction.

**Code**
- Règles `AR-xx` respectées ; noms clairs ; pas de duplication, de code mort, ni d'exception avalée.
- Pas de requête en base répétée dans une boucle.
- Rien qui n'ait été validé dans le plan.

**Interface**
- Textes en français ; erreurs affichées près du champ, saisie conservée.
- Chaque champ a un libellé ; tout est utilisable au clavier, avec un focus visible.
- Les listes vides et les erreurs ont un message compréhensible.
- Une action impossible n'est pas proposée, et reste refusée par le serveur.
