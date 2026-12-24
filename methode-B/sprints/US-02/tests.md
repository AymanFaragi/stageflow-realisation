# US-02 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-02.1 | unitaire | CA-02.1 | Création par Paul | Novatek, brouillon, valeurs saisies, ligne « aucun → brouillon » |
| T-02.2 | unitaire | CA-02.1, 02.3 | Durée 0/1/52/53, postes 0/1/50/51, titre 150/151, lieu 100/101, description 5 000/5 001, textes vides ou blancs | Accepté ou refusé |
| T-02.3 | unitaire | CA-02.2 | Soumission d'un brouillon | Soumise, ligne avec Nadia et la date |
| T-02.4 | unitaire | CA-02.3 | Modifier ou soumettre une offre soumise, publiée ou pourvue | Refus, contenu et historique inchangés |
| T-02.5 | unitaire | CA-02.3 | Service : offre absente, autre entreprise, version périmée | 404, 403, refus |
| T-02.6 | intégration | CA-02.1 | Paul crée l'offre du critère, puis aux limites hautes et basses | Valeurs en base |
| T-02.7 | intégration | CA-02.1 | Nadia porte le brouillon de Paul à 16 semaines | Modifié, toujours brouillon, sans nouvelle ligne d'historique |
| T-02.8 | intégration | CA-02.1 | Description de 5 000 caractères avec retours à la ligne du navigateur | Acceptée |
| T-02.9 | intégration | CA-02.2 | Nadia soumet | Soumise ; nom, heure de Paris et statuts affichés |
| T-02.10 | intégration | CA-02.3 | Chaque champ vide, trop long, hors limites ou non numérique ; filière inconnue | Message sur le champ, saisie conservée, rien en base |
| T-02.11 | intégration | CA-02.3 | Paul modifie ou soumet une offre soumise, publiée ou pourvue | Message, rien ne change |
| T-02.12 | intégration | CA-02.3 | Marc lit, modifie (saisie valide ou non) ou soumet une offre de Novatek ; sa liste | 403 ; liste sans Novatek |
| T-02.13 | intégration | CA-02.3 | Lina et Claire sur chaque adresse, saisie valide ou non | 403 |
| T-02.14 | intégration | CA-02.3 | Anonyme sur chaque adresse ; `POST` sans CSRF ; offre inexistante | Connexion ; 403 ; 404 |
| T-02.15 | intégration | CA-02.1 | Paul et Nadia modifient le même brouillon (D-28) | Second refusé, saisie conservée, demande de recharger |
| T-02.16 | intégration | CA-02.2 | Deux soumissions simultanées ; verrou tenu trop longtemps | Une seule ligne d'historique ; message |
| T-02.17 | intégration | CA-02.1 | Liste du tuteur : tous statuts ; boutons selon le statut ; texte échappé | « Modifier » et « Soumettre » seulement en brouillon |
| T-02.18 | intégration | CA-02.2 | Contraintes de `changement_offre` ; historique de démonstration d'O7, O8 et O10 | Refus en base ; lignes conformes |

- **Données utilisées :** créées par `JeuDeDonnees` dans une base vidée avant chaque test ; données de démonstration
  pour la fin de T-02.18.
- **Non testé, et pourquoi :** aucun test de bout en bout, car P1 n'est complet qu'après US-03 ; le clavier et
  l'affichage sont vérifiés à la main.
- **Commande :** `./mvnw clean verify`
