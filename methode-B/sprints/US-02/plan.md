# US-02 – Plan d'implémentation

**Début du sprint :** 2026-12-16 22:27. **Plan :** validé par AF le 2026-12-16, recommandations retenues.

## Par critère

| Critère | domaine et persistance | application | web et demonstration |
|---|---|---|---|
| CA-02.1 | `Offre.creer` et `Offre.modifier` ; limites de D-22 en constantes, refusées aussi par `ContenuOffre` ; lecture des offres d'une entreprise | `OffreEntrepriseService` : lister, lire, créer, modifier | Liste, détail et formulaire du tuteur ; lien depuis l'accueil |
| CA-02.2 | `Offre.soumettre` ; entité et table `changement_offre` ; chaque action écrit sa ligne d'historique | Soumettre, sous verrou | Bouton « Soumettre » ; historique à l'heure de Paris |
| CA-02.3 | `RegleNonRespecteeException` si l'offre n'est plus en brouillon | Ordre : verrou, 404, 403, état, version | Message sur chaque champ, saisie conservée ; redirection avec message |

**Transitions :** aucun → brouillon et brouillon → soumise. Toute autre est refusée.
**Décisions :** D-02, D-03, D-11, D-15, D-16, D-22, D-28, D-29.

## Droits

| Adresse | Anonyme | Étudiant, responsable | Tuteur |
|---|---|---|---|
| `GET /entreprise/offres` | connexion | 403 | offres de son entreprise |
| `GET /entreprise/offres/nouvelle`, `POST /entreprise/offres` | connexion | 403 | oui, pour son entreprise |
| `GET /entreprise/offres/{id}` | connexion | 403 | son entreprise, sinon 403 |
| `GET` et `POST /entreprise/offres/{id}/modifier` | connexion | 403 | son entreprise et en brouillon |
| `POST /entreprise/offres/{id}/soumettre` | connexion | 403 | son entreprise et en brouillon |

Un `POST` sans jeton CSRF reçoit 403. L'entreprise et l'auteur viennent de la session, jamais du formulaire.

## Choix

- Adresses `/entreprise/offres` et service séparé : les tests d'US-01 exigent qu'un tuteur reçoive 403 sur `/offres`.
- Contrôles de saisie par le serveur seulement : messages en français, aucun texte collé coupé en silence.
- Texte gardé tel que saisi ; seuls les retours à la ligne sont ramenés à un caractère.
- Filière inconnue envoyée à la main : message sur le champ.
- Attente trop longue d'un verrou : retour à l'accueil avec un message (`architecture.md` § 5).
- `changement_offre` n'a ni `motif` ni `automatique` : US-03 et US-06 les ajouteront.
- D-28 est incluse : `donnees.md` (I-12) et `architecture.md` l'exigent dès qu'une offre est modifiable.
- Démonstration : O7 et O10 ont leurs lignes de création et de soumission, O8 celle de création. Les offres publiées ou
  pourvue gardent le constructeur provisoire et un historique vide jusqu'à US-03 et US-06.
- `JeuDeDonnees` vide la nouvelle table et crée aussi Nadia, Marc et Alizé Conseil ; aucune vérification ne change.

**Dépendances :** aucune.

**Ordre :** documents → tests en échec → code → `clean verify` → essai dans l'interface → SonarQube → bilan.

## Risques et limites

- Les verrous de H2 ne sont pas encore éprouvés : T-02.16 donne un premier résultat.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.
- **Pas fait :** publication, refus et motif, lecture par le responsable (US-03) ; suppression d'une offre (D-03).
