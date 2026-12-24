# US-09 – Plan d'implémentation

**Début du sprint :** 2026-12-17 19:03. **Plan :** validé par AF avec modifications (Q1), puis modifié en cours de
génération (option A, trois tests existants complétés d'une date limite), validé le même jour.

## Par critère

| Critère | domaine et persistance | application | web |
|---|---|---|---|
| CA-09.1 | `Offre.dateLimite` (`LocalDate`), hors de `ContenuOffre` ; `creer` et `modifier` la reçoivent ; colonne `date_limite` | `OffreEntrepriseService.creer` et `modifier` la transmettent ; les records d'affichage la portent | `OffreForm.dateLimite` (ISO, facultatif) ; champ `type="date"` ; « Date limite de candidature : jj/mm/aaaa » sur l'offre, pour les trois rôles |
| CA-09.2 | `Offre.dateLimitePassee(instant)` ; `Candidature.empechement(…, instant)` ajoute le message de la date limite (D-36) | La recherche omet les offres dont la date est passée ; la consultation donne 403 sans candidature (comme D-13) ; `situer`, `verifierEnvoiPossible` et `envoyer` passent l'instant de l'horloge | Message via le gestionnaire existant ; redirection vers `/offres` |
| CA-09.3 | `soumettre` refuse une date absente ou passée (D-34) ; `publier` refuse une date passée (D-35) ; contrainte I-13 en base | `soumettre` et `publier` passent l'instant de l'horloge | Message sur la page de l'offre ; la modification hors brouillon est déjà refusée (D-02) |

**Décisions :** D-02, D-13, D-15, D-26, D-34 à D-38. **Transitions :** brouillon → soumise et soumise → publiée gagnent
une condition. Le passage de la date limite ne change aucun statut.

## Choix

- **Horloge (option A) :** un bean `Clock` (`HorlogeConfig`) donne l'instant des actions. Le domaine en déduit le jour
  à l'heure de Paris (`Calendrier.jour`, D-37). La ligne C-01 d'`architecture.md` § 3 est mise à jour.
- **Tests existants intacts (Q1) :** le constructeur de test d'`Offre` garde sa signature et reçoit la date fixe du
  31/12/2099 ; un second constructeur reçoit une date précise. Les anciennes signatures restent : `creer` sans date
  (brouillon sans date limite), `modifier` sans date (la date ne change pas), `empechement` sans instant (règles
  indépendantes du jour), constructeurs des services sans horloge (horloge du système).
- **Affichage :** `OffreDetail` ne change pas ; l'étudiant reçoit la date avec `SituationCandidature`.
- **Démonstration :** dates à J+n de `donnees.md` § 6, J étant le jour du démarrage à l'heure de Paris ; O3 à J−1.
- **Dépendances ajoutées :** aucune.

## Non fait

- Les autres `Instant.now()` (traitement, retrait, acceptation, refus d'une offre) restent tels quels (Q4).
- La date limite n'est pas affichée dans les listes (Q3).
