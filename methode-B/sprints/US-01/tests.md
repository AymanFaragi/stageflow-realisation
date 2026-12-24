# US-01 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-01.1 | unitaire | CA-01.2 | « DEVELOPPEUR » et « orle » sur les trois offres du critère | « Développeur Java » seule |
| T-01.2 | unitaire | CA-01.2 | Mot présent seulement dans la description | Offre trouvée |
| T-01.3 | unitaire | CA-01.2 | Critères vides, absents, entourés d'espaces ; un seul critère ; aucun résultat | Filtre ignoré ou appliqué |
| T-01.4 | unitaire | CA-01.3 | Service : offre absente, autre filière, chaque statut | 404, 403, ou détail si publiée |
| T-01.5 | unitaire | – | Règles AR-01 à AR-09 | Aucune violation |
| T-01.6 | intégration | CA-01.1 | Connexion réelle de Lina, offres de tous statuts dans deux filières | Seulement les publiées d'Informatique |
| T-01.7 | intégration | CA-01.2 | Recherche par HTTP ; recherche sans résultat | Bonne liste ; message et saisie conservée |
| T-01.8 | intégration | CA-01.3 | Mot de passe faux, puis identifiant inconnu | Le même message |
| T-01.9 | intégration | CA-01.3 | Anonyme sur `/`, `/offres`, `/offres/{id}` | Page de connexion |
| T-01.10 | intégration | CA-01.3 | Lina : offre de Gestion, brouillon, soumise, pourvue | 403, sans contenu de l'offre |
| T-01.11 | intégration | CA-01.3 | Lina : offre inexistante ; adresse mal formée | 404 ; page d'erreur sans détail technique |
| T-01.12 | intégration | CA-01.3 | Tuteur et responsable sur la liste et le détail | 403 |
| T-01.13 | intégration | CA-01.3 | Déconnexion avec, puis sans jeton CSRF | Session fermée ; 403 |
| T-01.14 | intégration | CA-01.1 | Deux démarrages, puis un avec la variable | Deux mots de passe différents, puis celui fixé |
| T-01.15 | intégration | CA-01.1 | Données de démonstration : comptes, offres, connexion de chaque rôle | Conformes à `donnees.md` § 6, mots de passe hachés |
| T-01.16 | intégration | – | Contraintes en base : durée 0/1/52/53, postes 0/1/50/51, longueurs au maximum et au-delà, identifiant en double, rattachement incohérent | Acceptées ou refusées |

- **Données utilisées :** créées par une classe utilitaire dans une base vidée avant chaque test ; données de
  démonstration pour T-01.14 et T-01.15. Le mot de passe est tiré au hasard.
- **Non testé, et pourquoi :** aucun test de bout en bout, car P1 n'est complet qu'après US-03 ; le clavier et
  l'affichage sont vérifiés à la main ; l'intégration continue ne tourne pas sans `push`.
- **Commande :** `./mvnw clean verify`
