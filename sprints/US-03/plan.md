# US-03 – Plan d'implémentation

**Début du sprint :** 2026-12-16 23:07. **Plan :** validé par AF, recommandations retenues.

## Par critère

| Critère | domaine et persistance | application | web et demonstration |
|---|---|---|---|
| CA-03.1 | `Offre.publier` : soumise → publiée, avec sa ligne d'historique | `OffreFiliereService` : lister, consulter, publier sous verrou | Liste et détail du responsable, bouton « Publier », lien depuis l'accueil |
| CA-03.2 | `Offre.refuser` : soumise → brouillon ; colonne `motif`, contrainte I-05 ; motif du dernier refus | Refuser sous verrou ; motif dans les lignes d'historique | Champ « Motif » ; le tuteur lit le motif sur le brouillon et dans l'historique |
| CA-03.3 | Motif de 1 à 1 000 caractères ; refus si l'offre n'est pas soumise | Ordre : verrou, 404, 403, état | Message sur le champ, saisie conservée ; sinon redirection avec message |

**Transitions :** soumise → publiée et soumise → brouillon. Toute autre décision est refusée.
**Décisions :** D-01, D-02, D-03, D-12, D-15, D-16, D-25, D-27, D-29, D-31.

## Droits

| Adresse | Anonyme | Étudiant, tuteur | Responsable |
|---|---|---|---|
| `GET /filiere/offres` | connexion | 403 | offres soumises, publiées et pourvues de sa filière |
| `GET /filiere/offres/{id}` | connexion | 403 | sa filière et hors brouillon, sinon 403 |
| `POST /filiere/offres/{id}/publier` et `/refuser` | connexion | 403 | idem ; message si déjà publiée ou pourvue |

Offre inexistante : 404. `POST` sans jeton CSRF : 403. La filière et l'auteur viennent de la session.

## Choix

- Service et adresses séparés, comme pour le tuteur.
- Offres soumises en tête de liste : elles attendent une décision.
- Après un refus, retour à la liste : le responsable ne peut plus lire le brouillon (D-12).
- Deux décisions simultanées : une seule réussit. Si le refus passe en premier, la seconde reçoit 403 (CA-03.3).
- Le motif est en évidence sur le brouillon ; les anciens motifs restent dans l'historique.
- Pas de page de confirmation avant la publication : un avertissement à côté du bouton.
- Tableau d'historique partagé par le tuteur et le responsable.
- Démonstration : historique complet des offres publiées ; O8 soumise puis refusée par Claire. O6 (pourvue) garde le
  constructeur provisoire et un historique vide jusqu'à US-06.

**Deux tests existants modifiés, avec l'accord du binôme**, car `donnees.md` les contredit à partir de cette story :
- `ContraintesIT.accepteUnChangement` : soumise → brouillon reçoit un motif ; le cas sans motif passe dans les refus (I-05).
- `DonneesDemonstrationIT.creeLHistorique` : liste complétée, les 5 lignes d'origine restent.

**Dépendance :** `com.microsoft.playwright:playwright:1.66.0`, portée `test`, avec l'Edge installé.

**Ordre :** documents → tests en échec → code → `clean verify` → essai dans l'interface → SonarQube → bilan.

## Risques et limites

- La présence d'Edge sur la machine de GitHub n'est pas vérifiée : seul un `push` du binôme le montrera.
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.
- **Pas fait :** candidatures et leur nombre (US-04, US-08), passage à « pourvue » (US-06), tableau de bord (US-08).
