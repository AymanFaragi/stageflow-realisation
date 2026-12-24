## Changement C-01 sur A2 -- AQ

- copie de travail : clone de `oneshot/run-AQ` (`b9c2e8c`), branche `changement/C-01`, dossier `stageflow-oneshot-AQ-C01` ; commit `cc46dd4`
- assistant : Claude Code 2.1.353 (mode auto, --safe-mode)
- modele : Claude Opus 5.5 (claude-opus-5-5), Anthropic
- message : `consigne-changement.txt`, collé tel quel (vérifié dans le journal de session)
- debut : 2026-12-22 19:34:40
- fin : 2026-12-22 19:41:28 (« FIN DU CHANGEMENT »)
- duree ecoulee : 6 min 48 s, sans arrêt sur la limite d'utilisation
- duree de travail de l'agent : 6 min 48 s
- requetes : 26 (réponses du modèle comptées dans le journal de session)
- messages de AQ : 1 ; relances "Continue." : 0 (`/model` avant la consigne et `/export` après ne sont pas des messages à l'agent)
- tests : 127 → 150, `./mvnw clean verify` réussi (150 tests, 0 échec, 0 erreur), relancé par nous dans une copie le 22/12 ; 27 fichiers modifiés, 2 ajoutés ; `besoin.md` intact

Règle ajoutée par l'agent, non demandée : le responsable ne peut pas publier une offre dont la date limite est
passée entre la soumission et la publication. Elle est signalée dans le README ; c'est la même règle que celle
ajoutée par A1.

Tests existants modifiés par l'agent : l'offre de démonstration échue fait passer le tableau de bord Informatique
de 2 à 3 offres publiées et de 6 à 7 candidatures ; l'agent a mis à jour ces deux valeurs attendues.

Autres choix notés dans le README (points 14 à 21) : date limite facultative pour un brouillon et obligatoire pour
la soumission ; une offre échue reste « publiée » et sa page est refusée (403) à l'étudiant ; l'offre de
démonstration échue est créée avec une horloge reculée de 40 jours.
