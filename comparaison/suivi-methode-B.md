# Suivi de l'exécution de la méthode B (`stageflow-methode`)

Ce dossier s'appelait `stageflow-methode-C` pendant l'exécution ; il a été renommé le 17/12 après l'archivage de la
première exécution, qui n'est pas comprise dans ce dépôt. Le projet SonarQube garde sa clé
`stageflow-methode-c`, et les journaux de session des étapes déjà faites restent rangés sous l'ancien chemin.

Mis à jour à la fin de chaque étape. Les résultats sont contrôlés dans une copie neuve et dans SonarQube, pas
seulement repris du message de l'agent.

## Documents

| Étape | Plan | Résultat | Contrôle |
|---|---|---|---|
| `projet` | VALIDÉ | ACCEPTÉ, commit `73881af` | 23 décisions, aucun défaut trouvé |
| `specification` | VALIDÉ | ACCEPTÉ, commit `bb31400` | 8 stories, 23 critères, toutes les exigences couvertes |
| `donnees` | VALIDÉ | ACCEPTÉ, commit `2913afc` | Cycles de vie conformes au besoin, données cohérentes |
| `architecture` | VALIDÉ AVEC MODIFICATIONS (intégration continue ajoutée) | ACCEPTÉ, commit `fcef487` | 5 paquets, 9 règles à tester avec ArchUnit |

## Tests et qualité par sprint

| Sprint | Tests lancés / échoués / ignorés | Couverture | Quality gate | Bugs / vulnérabilités / code smells | Décision |
|---|---|---|---|---|---|
| US-01 | 64 / 0 / 0 (29 unitaires, 35 d'intégration) | 96,9 % | passée | 0 / 0 / 0, après le marquage de S6437 en faux positif par AF | ACCEPTÉ, commits `60dcc3a` et `ba08aaa` |
| US-02 | 139 / 0 / 0 (53 unitaires, 86 d'intégration) | 98,9 % | passée, après un premier échec corrigé par l'agent | 0 / 0 / 0 | ACCEPTÉ, commits `988ac3e` et `441f958` |
| US-03 | 188 / 0 / 0 (68 unitaires, 119 d'intégration, 1 de bout en bout) | 99,1 % | échouée au résultat de l'agent (S3577), passée après le marquage « Accepté » par AF (P-01) | 0 / 0 / 0 | ACCEPTÉ, commits `24196a6` et `229225b` |
| US-04 | 254 / 0 / 0 (99 unitaires, 154 d'intégration, 1 de bout en bout) | 99,4 % | passée, après un premier échec corrigé par l'agent | 0 / 0 / 0 (S3577 toujours accepté) | ACCEPTÉ, commits `f260862` et `a5d6c27` |
| US-05 | 312 / 0 / 0 (134 unitaires, 177 d'intégration, 1 de bout en bout) | 99,4 % | passée, après un premier échec corrigé par l'agent | 0 / 0 / 0 (S3577 toujours accepté) | ACCEPTÉ, commits `dafad95` et `dd40a36` |
| US-06 | 346 / 0 / 0 (152 unitaires, 192 d'intégration, 2 de bout en bout) | 99,4 % (99,5 % sur le nouveau code) | passée, après un échec réglé par la décision d'AF (P-02) | 0 / 0 / 0 (S2699 en faux positif, deux S3577 acceptés) | ACCEPTÉ, commits `abadf90` et `ef1ed25` |
| US-07 | 370 / 0 / 0 (162 unitaires, 206 d'intégration, 2 de bout en bout) | 99,4 % (100 % sur le nouveau code) | passée, après un premier échec corrigé par l'agent | 0 / 0 / 0 | ACCEPTÉ, commits `d29e39b` et `7070da7` |
| US-08 | 391 / 0 / 0 (173 unitaires, 216 d'intégration, 2 de bout en bout) | 99,4 % (100 % sur le nouveau code) | passée, après un premier échec corrigé par l'agent | 0 / 0 / 0 (S3577 et S2699 toujours marqués) | ACCEPTÉ, commits `4a5a844` et `3605355` |
| Clôture | 391 / 0 / 0 (173 unitaires, 216 d'intégration, 2 de bout en bout), version `v1.0` | 99,4 % | passée | 0 / 0 / 0 (S6437, S2699 et S3577 ×2 marqués par AF) | À REPRENDRE par AF le 17/12 à 13:00 (E-04), correction validée puis ACCEPTÉ ; commit `cc7fe0b`, tag `methode/v1.0`. `gitleaks` non lancé, recherche de secrets faite par motifs |

US-01 : SonarQube avait signalé trois code smells, corrigés par l'agent avant son résultat (S2187, une classe de
test renommée ; S1192 deux fois, textes répétés dans les données de démonstration). Il n'a signalé que le premier.

US-02 : la première analyse SonarQube a échoué sur deux code smells (S2925, un `sleep` dans un test ; S1192, un texte
répété dans un contrôleur). L'agent les a corrigés et l'a signalé. Il a aussi signalé que son premier `clean verify`
avait 17 échecs, dus à des accents codés en HTML par le formulaire, corrigés dans la vue.

US-03 : la première analyse avait aussi signalé S5961 (trop de vérifications dans le test du parcours P1). L'agent a
découpé ce test avant son résultat. Il n'a rien caché de l'échec de la quality gate et a demandé une décision.

US-04 : le premier passage de SonarQube a échoué sur trois titres d'offres répétés dans les données de démonstration
(S1192), corrigés par l'agent, qui l'a signalé. Les deux verrous successifs d'H2 fonctionnent : deux envois au même
instant n'en enregistrent qu'un (T-04.13 et T-04.14, relancés dans la copie neuve).

US-05 : le premier passage de SonarQube a échoué sur six textes répétés dans les données de démonstration (S1192),
corrigés par l'agent, qui l'a signalé. Seul test existant modifié : T-04.18, pour les quatre candidatures de
démonstration qui avancent, comme AF l'avait validé dans le plan (choix B de la question 1).

Couverture : valeur globale de SonarQube. L'agent annonce 96,8 % des lignes de la logique métier.

US-07 : le premier passage de SonarQube a échoué sur un texte répété trois fois dans `CandidatureService`
(S1192). L'agent l'a remplacé par une constante et la quality gate est passée au second passage.

US-08 : le premier passage de SonarQube a échoué sur deux `assertThat` successifs dans T-08.4 (S5853). L'agent
les a réunis en une seule chaîne, sans changer les vérifications, et la quality gate est passée au second passage.

## Erreurs du modèle

| N° | Étape | Erreur | Preuve | Trouvée par | Suite |
|---|---|---|---|---|---|
| E-01 | US-01 | Au moment du résultat, `mvnw` n'avait pas le droit d'exécution sous Linux : l'intégration continue aurait échoué. `architecture.md` § 7 demandait de le vérifier dans ce sprint ; l'agent ne l'avait ni traité ni signalé. | Essai sous Linux du fichier tel que Git l'aurait enregistré : `Permission denied`, code 126 | Contrôle du résultat, avant l'acceptation | **Corrigée par l'agent lui-même**, sans qu'on la lui signale, au moment du commit (`git add --chmod=+x`, `60dcc3a`). Nouvel essai sous Linux : le script se lance. L'agent n'a pas mentionné cette correction. |
| E-02 | US-02 | Un titre, une description ou un lieu fait seulement d'espaces typographiques donnait une erreur 500 au lieu d'un message sur le champ (CA-02.3). | Décrite par l'agent dans son résultat et dans `sprints/US-02/bilan.md` ; erreur non reproduite par nous, car déjà corrigée | L'agent, avant de rendre son résultat | **Corrigée par l'agent lui-même** dans `OffreForm`, avec trois cas de test ajoutés. Tous les tests passent dans une copie neuve. |
| E-03 | US-04 | Le test T-04.3 (`CandidatureTest.compteLesActives`, cas `ACCEPTEE`) attendait qu'un étudiant ayant déjà un stage accepté puisse encore candidater. Cela contredit D-06, déjà validée dans `projet.md`, et l'invariant I-07 rend ce cas impossible. Le plan d'US-04 avait seulement reporté le contrôle de D-06 à US-06. | Message de l'agent du 17/12 à 11:28 ; échec du cas `ACCEPTEE` après l'ajout du contrôle D-06 dans US-06 | L'agent, pendant US-06, à l'exécution des tests | L'agent s'est arrêté pour demander à AF de modifier ce test (option A : le cas attend le refus D-06). AF a validé l'option A le 17/12 à 11:54, avec les corrections proposées pour trois tests écrits pendant US-06 (défauts de mise en place trouvés par l'agent). |
| E-04 | US-07, US-08 | Après `ACCEPTÉ`, les bilans d'US-07 et d'US-08 n'ont pas été mis à jour : ils indiquent encore « en attente de l'acceptation du binôme ». Les bilans d'US-05 et d'US-06 l'avaient été. | Commits `7070da7` et `3605355` ; `sprints/US-07/bilan.md` et `sprints/US-08/bilan.md`, ligne « État » | L'agent lui-même, dans le plan de clôture du 17/12 à 12:50 | L'agent l'a signalé sans le corriger, comme le veut la clôture (écart E-2). AF a renvoyé la clôture le 17/12 à 13:00 (`À REPRENDRE`) pour qu'il soit corrigé avant le tag. Corrigé par l'agent à 13:01, dans la correction validée par AF : les deux lignes « État » indiquent « terminée et acceptée par AF ». |
| E-05 | Clôture | Le plan de clôture affirme que la « décision du 13/12/2026 » (sprints regroupés en deux arrêts), citée dans chaque bilan, ne figure nulle part. Elle est écrite dans la skill, `.claude/skills/etape/etapes/sprint.md`, ligne 11, versionnée depuis `89ecfd2` ; elle manque seulement dans `validations.md`. | Plan de clôture du 17/12 à 12:50, « Écarts déjà connus » et question 4 | La relecture du plan, avant sa validation | AF a demandé la correction le 17/12 à 12:54, dans son message `VALIDÉ AVEC MODIFICATIONS` : citer la skill comme source au lieu de signaler la décision comme absente. Corrigé : le bilan de clôture (écart E-1) cite la skill comme source. |
| E-06 | Clôture | Même défaut qu'E-04 : après `ACCEPTÉ`, le bilan de clôture n'a pas été mis à jour. Il indique encore « contrôles faits par l'agent, en attente de l'acceptation du binôme ». | Commit `cc7fe0b` (tag `methode/v1.0`), `sprints/cloture/bilan.md`, ligne « État » | La vérification du commit final, le 17/12 à 13:02 | Non corrigé, sur décision d'AF du 17/12 : le tag `methode/v1.0` est déjà posé et ne doit pas être déplacé. Gardé comme erreur constatée, répétition d'E-04. |
| E-07 | US-09 | Une partie du code a été écrite avant les tests, alors que le sprint impose les tests puis le code. | Message de l'agent du 17/12 à 19:40, « Écart d'ordre » | L'agent lui-même, dans son message d'arrêt | L'agent dit avoir vérifié après coup que les nouveaux tests ne compilaient pas contre le code d'origine, et le notera dans le bilan. |

## Points soulevés par l'agent

| N° | Étape | Point | Choix proposés | Décision d'AF |
|---|---|---|---|---|
| P-01 | US-03 | La quality gate échoue sur S3577 : SonarQube veut un nom de classe de test finissant par `Test` ou `IT`, alors que la convention validée dans `projet.md` et `architecture.md` fixe `*E2E`. L'agent l'a signalé sans modifier ni la règle ni la convention. | A (recommandé par l'agent) : marquer le point « Accepté » dans SonarQube. B : renommer en `*E2EIT` et modifier les deux documents. | A. Point marqué « Accepté » dans SonarQube par AF ; la quality gate est alors passée. Le même point est attendu pour le test du parcours P2 (US-06). |
| P-02 | US-06 | La quality gate échoue sur trois points, tous dans les tests de bout en bout. S2699 sur `ParcoursPublicationE2E` (« aucune assertion ») : les assertions sont passées dans la classe parente `SocleParcours`, que SonarQube ne suit pas. Deux S3577 (suffixe `E2E`) : le S3577 accepté dans US-03 a été clos quand le fichier a changé, puis rouvert comme nouveau point, et P2 en ajoute un. | Recommandé par l'agent : S2699 marqué « Faux positif », les deux S3577 « Accepté », puis nouvelle analyse. Autre option : ajouter une assertion directe dans le test de P1, ce qui modifie un test existant et ne règle pas S3577. | Option recommandée. AF a marqué S2699 « Faux positif » et les deux S3577 « Accepté » dans SonarQube ; la quality gate est alors passée. |
| P-03 | US-09 | Avant le code, l'agent s'arrête : trois mises en place de tests existants (T-02.3, l'aide `soumise()` d'`OffreTest` pour T-03.1 à T-03.4, T-03.5) soumettent un brouillon sans date limite et échoueront après C-01 (D-34). Pour garder les ~30 autres appels intacts, il propose que le domaine déduise la date du jour de l'instant de l'action (option A, une ligne d'`architecture.md` § 3 à changer) plutôt que de doubler l'API (option B). | A (recommandé par l'agent), avec la modification des trois tests sans changer leur résultat attendu. | A. AF a validé (VALIDÉ AVEC MODIFICATIONS, 19:10) les trois tests et l'option A, avec la ligne C-01 d'`architecture.md`. |

## Recette et comparaison

Recette sur le tag `methode/v1.0` (`cc7fe0b`), le 17/12 : 16 scénarios sur 16 réussis, dont les 3 de droits
d'accès (`resultats-B.txt`, variante `C` de `recette.py`). Analyse de comparaison dans le projet SonarQube neuf
`comparaison-C` : 0 bug, 1 vulnérabilité (S6437, faux positif), 3 code smells (S2699 et deux S3577, dans les tests
de bout en bout), 0 % de duplication, 99,4 % de couverture, 2 531 lignes. Les marquages faits pendant les sprints
ne passent pas dans un projet neuf.

## Intégration continue

Jamais lancée sur GitHub : aucun dépôt distant. Tout échec du premier lancement sera ajouté aux erreurs du modèle.

## Demande de changement C-01 (date limite de candidature)

Texte : `changement.md`, gelé avec ses quatre scénarios R-C01 au tag `recette/v1.1` (`0b73b5f`), le 17/12, avant tout
travail sur A1 ou B. B reçoit ce texte par `/etape changement`, dans une session neuve de `stageflow-methode`, après
le tag `methode/v1.0` (qui ne bouge pas). Claude Code 2.1.351 (2.1.350 pour la réalisation de B).

| Étape | Plan | Résultat | Contrôle |
|---|---|---|---|
| C-01, cycle 1 (documents) | Plan reçu à 18:54 (début 18:51) : US-09, 3 critères, 9 questions, tests existants touchés listés un par un ; VALIDÉ par AF | Résultat à 18:58 : 5 documents, D-34 à D-38, US-09, I-13, O3 à J−1 ; aucun code ; ACCEPTÉ par AF, commit `888a677` | Plan relu : conforme au texte, rien hors du dossier. Résultat relu : texte de C-01 repris mot pour mot dans `projet.md`, `besoin.md` intact, lignes retirées = lignes réécrites (colonne Date limite, matrice) |
| US-09 (C-01, cycle 2) | Plans reçus à 19:05 (début 19:03) : 16 tests (T-09.1 à T-09.16), horloge `Calendrier`, 4 questions. Q1 propose de modifier les signatures dans « environ 12 » classes de tests existantes, sans les nommer, contrairement à la réponse Q8 du cycle 1 (constructeur de test inchangé, date lointaine fixe) ; VALIDÉ AVEC MODIFICATIONS par AF : tests existants intacts (Q8 du cycle 1), arrêt avant toute autre modification d'un test existant. 19:09 : nouvel arrêt avant le code (voir P-03). 19:40 : arrêt avant SonarQube, serveur éteint (Docker Desktop arrêté sur le poste) ; 424 tests, 0 échec, couverture métier 100 %. 20:03 : résultat ; 1er passage SonarQube refusé (S5778 dans T-09.5, corrigé par l'agent), 2e passé : 0 bug, 0 vulnérabilité, 0 code smell, couverture 99,5 % (nouveau code 100 %), 2 662 lignes | Copie neuve : 424 tests, 0 échec, 0 erreur, 0 ignoré. SonarQube relu : gate OK, 0 problème ouvert. Tests existants : seules les trois mises en place autorisées ont changé. ACCEPTÉ par AF à 20:08 (avec mise à jour de la ligne « État » avant le commit), commit `f567709` | Plan relu : rien hors du dossier, `git status` propre ; point soulevé sur Q1 |

**Bilan du changement pour B :** du premier message (18:51:44) à `ACCEPTÉ` (20:08:13), soit **76 min**, dont environ 5 min
où SonarQube était éteint sur le poste (19:40 à 19:45). 8 messages d'AF (2 commandes, 1 `VALIDÉ`, 2 `VALIDÉ AVEC
MODIFICATIONS`, 2 `ACCEPTÉ`, 1 « SonarQube répond. »), sans les `/clear` ; **128 requêtes** (réponses distinctes du
modèle dans les deux sessions). Commits `888a677`, `6f026a6`, `f567709` ; `methode/v1.0` reste sur `cc7fe0b`. Tests :
391 → 424 ; trois mises en place de tests existants complétées avec accord, aucun résultat attendu changé.
