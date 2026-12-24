# US-01 – Plan d'implémentation

**Début du sprint :** 2026-12-16 21:45. **Plan :** validé par AF le 2026-12-16, recommandations retenues.

## Par critère

| Critère | domaine et persistance | application | web et demonstration |
|---|---|---|---|
| CA-01.1 | `Offre`, `Utilisateur`, `Filiere`, `Entreprise` ; lecture des seules offres publiées d'une filière | `CompteService` charge le compte ; `OffreService` liste les offres | Connexion, accueil, liste ; comptes et offres fictifs, mot de passe affiché dans la console |
| CA-01.2 | `RechercheOffre` : texte partiel, sans casse ni accents | `OffreService` l'applique aux offres visibles (D-33) | `GET /offres?motCle=…&lieu=…`, saisie conservée, message si rien ne correspond |
| CA-01.3 | – | 404 si l'offre n'existe pas, puis 403 si elle est d'une autre filière ou non publiée | Tout est fermé sauf la connexion et le style ; pages 403, 404 et erreur générale |

## Droits

| Adresse | Anonyme | Étudiant | Tuteur, responsable |
|---|---|---|---|
| `/connexion`, style | oui | oui | oui |
| `/` | connexion | redirigé vers `/offres` | page d'accueil |
| `/offres`, `/offres/{id}` | connexion | sa filière, offres publiées | 403 |
| `POST /deconnexion` | – | oui | oui |
| toute autre adresse | connexion | 404 | 404 |

**Décisions :** D-13, D-15, D-17 à D-19, D-21 à D-23, D-30 à D-33. **Transitions :** aucune.

## Choix

- Un constructeur d'`Offre` reçoit le statut. Il sert seulement à la démonstration et aux tests ; US-02 et US-03 le
  remplacent par les vraies actions et leur historique.
- Tuteur et responsable arrivent sur une page d'accueil qui indique qu'aucune fonction n'est encore disponible.
- Une offre pourvue donne toujours 403 à l'étudiant ; l'exception de D-13 arrive avec US-04.
- L'identifiant est accepté avec des majuscules à la connexion.
- Si `STAGEFLOW_DEMO_PASSWORD` est définie, la console ne montre pas sa valeur.
- `projet.md` § 5, point 1, est aligné sur le rythme à deux arrêts.

**Dépendances :** celles d'`architecture.md` § 8, sauf Playwright, ajouté dans US-03.

**Ordre :** squelette → tests en échec → code → `clean verify` → essai dans l'interface → SonarQube → bilan.

## Risques et limites

- L'intégration continue n'est vérifiable qu'après un `push` du binôme ; Edge n'y servira qu'à partir de US-03.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.
- **Pas fait :** historique, candidatures, création d'offre, blocage après plusieurs mots de passe faux.
