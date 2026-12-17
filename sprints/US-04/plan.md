# US-04 – Plan d'implémentation

**Début du sprint :** 2026-12-17 00:00. **Plan :** validé par AF, recommandations retenues.

## Par critère

| Critère | domaine et persistance | application | web et demonstration |
|---|---|---|---|
| CA-04.1 | `Candidature` (action `envoyer`), `ChangementCandidature`, `StatutCandidature`, `LimitesCandidature`, tables et contrainte I-03 | `CandidatureService` : envoyer, lister les siennes, consulter | Formulaire sur la page de l'offre, « Mes candidatures », détail avec historique |
| CA-04.2 | Lettre de 1 à 5 000 caractères, 5 actives au plus, une par offre, offre publiée de sa filière | Ordre : verrou de l'étudiant, verrou de l'offre, 404, 403, règles | Message sur la lettre, saisie conservée ; sinon redirection avec message |
| CA-04.3 | – | 403 si la candidature est celle d'un autre | Adresses réservées à l'étudiant |

**Transition :** aucun → soumise. **Décisions :** D-04, D-05, D-13, D-15, D-16, D-22, D-26, D-29.

## Droits

| Adresse | Anonyme | Tuteur, responsable | Étudiant |
|---|---|---|---|
| `POST /offres/{id}/candidater` | connexion | 403 | offre publiée de sa filière ; pourvue : message ; autre filière, brouillon ou soumise : 403 |
| `GET /candidatures` | connexion | 403 | les siennes seulement |
| `GET /candidatures/{id}` | connexion | 403 | la sienne, sinon 403 |

Objet inexistant : 404. `POST` sans jeton CSRF : 403. L'étudiant vient toujours de la session.

## Choix

- Le formulaire est sur la page de l'offre. S'il est inutile (déjà candidaté, 5 actives), une explication le remplace ;
  le serveur vérifie quand même.
- Après un envoi, l'étudiant arrive sur sa candidature. Après un refus, il revient à la liste des offres, toujours
  lisible.
- Si plusieurs refus s'appliquent : déjà candidaté, puis offre pourvue, puis 5 actives.
- Un étudiant lit une offre pourvue à laquelle il a candidaté (D-13). La recherche ne montre que les offres publiées.
- L'accueil transmet à `/offres` le message « Réessayez », jusqu'ici perdu pour un étudiant (bilan de US-02).
- Un doublon refusé par la base donne un message, pas une page d'erreur.
- Démonstration : les 9 candidatures de `donnees.md` hors O6, toutes soumises par la vraie action. US-05 à US-07 les
  feront avancer ; O6 attend US-06. `donnees.md` § 6 est corrigé en ce sens.
- Aucun test existant n'est modifié ; des ajouts seulement.

**Dépendances ajoutées :** aucune.

**Ordre :** documents → tests en échec → code → `clean verify` → essai dans l'interface → SonarQube → bilan.

## Risques et limites

- H2 n'a pas encore été essayé avec deux verrous successifs (T-04.13, T-04.14).
- Les étapes du sprint sont regroupées en deux arrêts (décision du 13/12/2026), contrairement à `AGENTS.md`.
- **Pas fait :** traitement par le tuteur (US-05) ; acceptation, blocage après un stage accepté (CA-06.3), mention
  « automatique » et nom masqué d'un autre étudiant (US-06) ; retrait (US-07).
