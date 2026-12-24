## Changement C-01 sur A1 -- AF

- copie de travail : clone de `oneshot/run-AF` (`3650cb5`), branche `changement/C-01`, dossier `stageflow-oneshot-AF-C01` ; commit `7cd2e02`
- assistant : Claude Code 2.1.352 (mode auto, --safe-mode)
- modele : Claude Opus 5.5 (claude-opus-5-5), Anthropic
- message : `consigne-changement.txt`, collé tel quel (vérifié dans le journal de session)
- debut : 2026-12-17 20:12:01
- fin : 2026-12-17 21:14:45 (« FIN DU CHANGEMENT »)
- duree ecoulee : 62 min 44 s, dont 54 min d'arrêt sur la limite d'utilisation du compte
- duree de travail de l'agent : 8 min 44 s (20:12:01 → 20:16:58, puis 21:10:58 → 21:14:45)
- requetes : 34 (réponses du modèle comptées dans le journal de session)
- messages de AF : 1 ; relances "Continue." : 0
- tests : 96 → 113, `./mvnw clean verify` réussi (113 tests, 0 échec, 0 erreur), relancé par nous dans une copie le 17/12 ; 27 fichiers modifiés, 1 ajouté ; `besoin.md` intact

Interruption : à 20:16:58, la limite d'utilisation du compte a été atteinte. L'agent a résumé ce qui restait à
faire (tests jamais lancés, README à mettre à jour) sans écrire la ligne de fin. Claude Code a repris la session
de lui-même à 21:10:58, à la remise à zéro de la limite, avec son message automatique de reprise. AF n'a rien
envoyé. Après la reprise, l'agent a lancé les tests, corrigé un échappement d'apostrophe dans deux vues, ajouté un
test, mis à jour le README et écrit « FIN DU CHANGEMENT ».

Règle ajoutée par l'agent, non demandée : le responsable ne peut pas publier une offre dont la date limite est
passée. Elle est signalée dans le README (choix 18).
