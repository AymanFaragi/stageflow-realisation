# US-03 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-03.1 | unitaire | CA-03.1 | Publier une offre soumise | Publiée ; ligne avec Claire et la date, sans motif |
| T-03.2 | unitaire | CA-03.2 | Refuser, puis corriger et soumettre à nouveau | Brouillon modifiable ; motif du dernier refus ; historique complet |
| T-03.3 | unitaire | CA-03.3 | Motif absent, vide, blanc, de 1, 1 000 et 1 001 caractères | Accepté ou refusé ; rien ne change en cas de refus |
| T-03.4 | unitaire | CA-03.3 | Publier ou refuser une offre en brouillon, publiée ou pourvue | Refus, historique inchangé |
| T-03.5 | unitaire | CA-03.3 | Service : offre absente, autre filière, brouillon | 404, 403, 403 |
| T-03.6 | intégration | CA-03.1 | Claire publie ; Lina cherche avant et après | Absente puis trouvée ; nom, heure de Paris et statuts affichés |
| T-03.7 | intégration | CA-03.2 | Claire refuse avec « Préciser les missions » | Retour à la liste ; Paul et Nadia lisent le motif et modifient l'offre |
| T-03.8 | intégration | CA-03.2 | Motif de 1 000 caractères avec retours à la ligne ; motif contenant du HTML | Accepté ; texte échappé |
| T-03.9 | intégration | CA-03.3 | Motif vide, blanc ou de 1 001 caractères | Message sur le champ, saisie conservée, rien en base |
| T-03.10 | intégration | CA-03.3 | Claire publie ou refuse une offre publiée ou pourvue, motif valide ou non | Message, rien ne change |
| T-03.11 | intégration | CA-03.3 | Claire lit, publie ou refuse un brouillon ; Yves, une offre soumise d'Informatique | 403, même avec un motif invalide |
| T-03.12 | intégration | CA-03.3 | Paul et Lina sur chaque adresse | 403 |
| T-03.13 | intégration | CA-03.3 | Anonyme ; `POST` sans CSRF ; offre inexistante | Connexion ; 403 ; 404 |
| T-03.14 | intégration | CA-03.3 | Paul et Claire tentent de supprimer, dépublier ou clore une offre publiée | Action inexistante (404 ou 405), rien ne change |
| T-03.15 | intégration | CA-03.1 | Liste de Claire ; boutons selon le statut | Sa filière sans brouillon ; boutons seulement si soumise |
| T-03.16 | intégration | CA-03.1, 03.2 | Publication et refus simultanés | Une seule décision, une seule ligne d'historique |
| T-03.17 | intégration | CA-03.2 | Contrainte I-05 ; historique de démonstration | Refus en base ; lignes conformes à `donnees.md` |
| T-03.18 | bout en bout | CA-03.1, 03.2 | Parcours P1 complet, au clavier, dans Edge | Lina trouve l'offre avec « java » à « Orléans » |

- **Données utilisées :** créées par `JeuDeDonnees` dans une base vidée avant chaque test ; données de démonstration
  pour la fin de T-03.17 et pour T-03.18.
- **Non testé automatiquement :** la visibilité du focus et l'aspect des pages, vérifiés dans l'interface.
- **Commande :** `./mvnw clean verify`
