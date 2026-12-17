# Validations

Type : plan ou résultat. Décision : VALIDÉ, VALIDÉ AVEC MODIFICATIONS, ACCEPTÉ ou À REPRENDRE.

| Date | Étape | Type | Objet | Décision | Défauts ou modifications | Par |
|---|---|---|---|---|---|---|
| 2026-12-16 | projet | plan | Plan de `projet.md` : stack, conventions, commandes, 23 questions | VALIDÉ | – | AF |
| 2026-12-16 | projet | résultat | `projet.md` : stack, conventions, commandes, décisions D-01 à D-23 | ACCEPTÉ | – | AF |
| 2026-12-16 | specification | plan | Plan de `specification.md` : 8 stories, ordre des sprints, 2 parcours, 6 questions | VALIDÉ | – | AF |
| 2026-12-16 | specification | résultat | `specification.md` : 8 stories, 23 critères, matrice, 2 parcours ; `projet.md` : D-24 à D-26 | ACCEPTÉ | – | AF |
| 2026-12-16 | donnees | plan | Plan de `donnees.md` : 7 entités, 2 cycles de vie, données de démonstration, 5 questions | VALIDÉ | – | AF |
| 2026-12-16 | donnees | résultat | `donnees.md` : 7 entités, 2 cycles de vie, 12 invariants, données de démonstration ; `projet.md` : D-27 à D-29 | ACCEPTÉ | – | AF |
| 2026-12-16 | architecture | plan | Plan de `architecture.md` : 5 paquets, 9 règles AR, sécurité, tests, 4 questions | VALIDÉ AVEC MODIFICATIONS | Question 1 = oui, une intégration continue simple avec GitHub Actions, qui lance ./mvnw verify à chaque push, sans SonarQube et sans secret. Le fichier est créé dans US-01. Recommandations acceptées pour les autres questions. | AF |
| 2026-12-16 | architecture | résultat | `architecture.md` : 5 paquets, 9 règles AR, sécurité, tests, intégration continue ; `projet.md` : D-30 à D-33 | ACCEPTÉ | – | AF |
| 2026-12-16 | US-01 | plan | US-01, plans d'implémentation et de tests : 16 tests, 4 questions | VALIDÉ | – | AF |
| 2026-12-16 | US-01 | résultat | US-01, story complète : 64 tests, quality gate passée | ACCEPTÉ | S6437 : faux positif, marqué comme tel dans SonarQube. | AF |
| 2026-12-16 | US-02 | plan | US-02, plans d'implémentation et de tests : 18 tests, 4 questions | VALIDÉ | – | AF |
| 2026-12-16 | US-02 | résultat | US-02, story complète : 139 tests, quality gate passée | ACCEPTÉ | – | AF |
| 2026-12-16 | US-03 | plan | US-03, plans d'implémentation et de tests : 18 tests, 4 questions | VALIDÉ | – | AF |
| 2026-12-16 | US-03 | résultat | US-03, story complète : 188 tests, quality gate passée | ACCEPTÉ | Choix A, S3577 marqué « Accepté » dans SonarQube. | AF |
| 2026-12-17 | US-04 | plan | US-04, plans d'implémentation et de tests : 18 tests, 4 questions | VALIDÉ | – | AF |
| 2026-12-17 | US-04 | résultat | US-04, story complète : 254 tests, quality gate passée | ACCEPTÉ | – | AF |
| 2026-12-17 | US-05 | plan | US-05, plans d'implémentation et de tests : 14 tests, 4 questions | VALIDÉ | Questions sans réponse : recommandations appliquées, dont la mise à jour de T-04.18 pour les données de démonstration (choix B). | AF |
| 2026-12-17 | US-05 | résultat | US-05, story complète : 312 tests, quality gate passée | ACCEPTÉ | – | AF |
| 2026-12-17 | US-06 | plan | US-06, plans d'implémentation et de tests : 16 tests, 4 questions | VALIDÉ | Questions sans réponse : recommandations appliquées, dont la mise à jour de T-02.18, T-03.17, T-04.18 et T-05.14 pour les données de démonstration (choix B). | AF |
| 2026-12-17 | US-06 | plan | Correction de tests en cours de sprint : T-04.3 contredit D-06 ; 3 défauts de mise en place dans T-06.5, T-06.7 et le contexte partagé des *E2E | VALIDÉ AVEC MODIFICATIONS | Option A pour T-04.3, et les corrections proposées pour les trois tests d'US-06. | AF |
| 2026-12-17 | US-06 | résultat | US-06, story complète : 346 tests, quality gate passée après décision sur 3 problèmes SonarQube | ACCEPTÉ | S2699 marqué « Faux positif » et les deux S3577 « Accepté » dans SonarQube. | AF |
| 2026-12-17 | US-07 | plan | US-07, plans d'implémentation et de tests : 9 tests, 4 questions | VALIDÉ | Questions sans réponse : recommandations appliquées, dont la mise à jour de T-04.18 et T-05.14 pour les données de démonstration (choix B). | AF |
| 2026-12-17 | US-07 | résultat | US-07, story complète : 370 tests, quality gate passée | ACCEPTÉ | – | AF |
| 2026-12-17 | US-08 | plan | US-08, plans d'implémentation et de tests : 8 tests, 4 questions | VALIDÉ | Questions sans réponse : recommandations appliquées, dont la modification de T-06.16 pour l'étape 5 de P2 ; initiales AF. | AF |
| 2026-12-17 | US-08 | résultat | US-08, story complète : 391 tests, quality gate passée | ACCEPTÉ | – | AF |
| 2026-12-17 | cloture | plan | Plan de clôture : `README.md`, rapport `sprints/cloture/bilan.md`, 6 contrôles, 8 écarts connus, 5 questions | VALIDÉ AVEC MODIFICATIONS | La décision du 13/12/2026 est notée dans `.claude/skills/etape/etapes/sprint.md`, ligne 11 ; la citer comme source dans le bilan au lieu de la signaler comme absente. Pour le reste, réponses recommandées. | AF |
| 2026-12-17 | cloture | résultat | `README.md`, `sprints/cloture/bilan.md` : 391 tests, quality gate passée, essai dans un clone réussi, 8 écarts | À REPRENDRE | Écart E-2 : les bilans d'US-07 et d'US-08 disent encore « en attente de l'acceptation du binôme » alors qu'ils sont acceptés dans validations.md ; mettre leur ligne « État » à jour comme pour US-05 et US-06. Garder E-3 (version 1.0.0-SNAPSHOT) comme limite connue, sans modifier le pom.xml. | AF |
| 2026-12-17 | cloture | plan | Correction E-2 : ligne « État » des bilans d'US-07 et d'US-08 ; E-3 gardée comme limite connue dans le bilan de clôture et le `README.md` | VALIDÉ | – | AF |
| 2026-12-17 | cloture | résultat | Livraison : `README.md`, `sprints/cloture/bilan.md`, E-2 corrigé, E-3 en limite connue | ACCEPTÉ | – | AF |
| 2026-12-17 | C-01 | plan | Changement C-01, date limite de candidature : analyse d'impact, cycle 1 des documents (`projet.md`, `specification.md` avec US-09, `donnees.md`, `architecture.md`), 9 questions | VALIDÉ | Questions sans réponse : recommandations appliquées (Q2 = A). | AF |
| 2026-12-17 | C-01 | résultat | Cycle 1 de C-01 : `projet.md` (D-34 à D-38, § 7 Changements), `specification.md` (US-09), `donnees.md` (date_limite, I-13, O3 à J−1), `architecture.md` | ACCEPTÉ | – | AF |
| 2026-12-17 | US-09 | plan | US-09, plans d'implémentation et de tests : 16 tests, 4 questions | VALIDÉ AVEC MODIFICATIONS | Q1 – garder les tests existants intacts autant que possible, comme validé au cycle 1 de C-01 (question 8) : le constructeur de test existant d'Offre reste inchangé et reçoit une date limite lointaine et fixe (31/12/2099) ; un second constructeur pour les tests qui ont besoin d'une date précise. Les mises en place partagées (JeuDeDonnees, SocleEntreprise) peuvent recevoir une date à J+30. Si un autre test existant doit malgré tout changer, s'arrêter et le donner avec sa raison avant de le modifier. Q1 (b) accepté. Q2 à Q4 : réponses recommandées. | AF |
| 2026-12-17 | US-09 | plan | Plan modifié en cours de génération : 3 tests existants soumettent un brouillon sans date limite ; option A (date du jour déduite de l'instant de l'action) | VALIDÉ AVEC MODIFICATIONS | Modification des trois tests acceptée (T-02.3, l'aide soumise() d'OffreTest pour T-03.1 à T-03.4, et T-03.5), uniquement pour donner une date limite au brouillon, sans changer leurs résultats attendus. Option A, avec la mise à jour de la ligne C-01 d'architecture.md § 3. | AF |
| 2026-12-17 | US-09 | résultat | US-09, story complète : 424 tests, quality gate passée au 2e contrôle | ACCEPTÉ | Avant le commit, ligne « État » de sprints/US-09/bilan.md mise à jour : terminée et acceptée par AF, comme pour US-05 et US-06. | AF |
