# StageFlow Lite -- Cahier de recette

Rédigé à partir du seul `besoin.md`. Le cahier est gelé au tag `recette/v1` : ensuite, seules les cases « Résultat » sont remplies.

## Règles d'exécution

- Les scénarios sont exécutés de la même façon sur A1, A2 (les deux exécutions de l'approche A) et B.
- Avant chaque scénario, l'application est relancée avec ses données de démonstration d'origine.
- Les comptes utilisés sont les comptes de démonstration de l'application testée. Les offres et les candidatures nécessaires au préalable sont créées dans l'application si elles n'existent pas.
- Résultat : `[x]` si tout l'attendu est constaté, `[-]` sinon. Un scénario impossible à exécuter (fonction absente, compte manquant, application qui ne démarre pas) est un échec.
- Accès par adresse (EF-02) : l'adresse d'une page est copiée avec un premier utilisateur, puis ouverte avec un second. Si l'élément n'a pas de page à lui, on vérifie qu'il n'apparaît dans aucune page du second utilisateur.

## EF-01 -- Connexion

### R-EF01-01 -- Connexion de chaque rôle (EF-01)
Préalable : la liste des comptes de démonstration est connue.
Action    : se connecter avec un compte étudiant, un compte tuteur et un compte responsable ; puis essayer un de ces identifiants avec un mot de passe faux.
Attendu   : chaque compte donne accès aux fonctions de son rôle ; le mot de passe faux est refusé ; les comptes couvrent au moins deux filières et deux entreprises.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-02 -- Droits d'accès

### R-EF02-01 -- Candidature d'un autre étudiant (EF-02)
Préalable : l'étudiant 1 a une candidature.
Action    : se connecter avec l'étudiant 2, consulter ses candidatures, puis ouvrir l'adresse de la candidature de l'étudiant 1.
Attendu   : la candidature de l'étudiant 1 n'apparaît pas et l'accès par adresse est refusé, sans afficher son contenu.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-EF02-02 -- Offre et candidatures d'une autre entreprise (EF-02)
Préalable : une offre de l'entreprise 1 a reçu une candidature.
Action    : se connecter avec un tuteur de l'entreprise 2, consulter ses offres, puis ouvrir les adresses de l'offre et de la candidature de l'entreprise 1.
Attendu   : ni l'offre ni la candidature n'apparaissent et les accès par adresse sont refusés, sans afficher leur contenu.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-EF02-03 -- Offre d'une autre filière (EF-02)
Préalable : une offre soumise cible la filière 1.
Action    : se connecter avec le responsable de la filière 2, consulter les offres, puis ouvrir l'adresse de cette offre et tenter de la publier.
Attendu   : l'offre n'apparaît pas, l'accès par adresse est refusé et l'offre reste soumise.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-03 -- Création d'une offre

### R-EF03-01 -- Créer, modifier et soumettre une offre (EF-03)
Préalable : un tuteur est connecté.
Action    : créer une offre avec titre, description, filière ciblée, durée en semaines, lieu et nombre de postes ; modifier son titre ; la soumettre.
Attendu   : l'offre est en brouillon après sa création, le nouveau titre est enregistré, puis l'offre est soumise.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-04 -- Validation d'une offre

### R-EF04-01 -- Publier une offre soumise (EF-04)
Préalable : une offre soumise cible la filière du responsable.
Action    : se connecter avec ce responsable et publier l'offre ; puis se connecter avec un étudiant de la filière.
Attendu   : l'offre est publiée et l'étudiant la voit.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-EF04-02 -- Refuser une offre avec un motif (EF-04)
Préalable : une offre soumise cible la filière du responsable.
Action    : tenter de refuser l'offre sans motif, puis la refuser avec un motif.
Attendu   : le refus sans motif n'est pas accepté ; après le refus avec motif, l'offre est de nouveau en brouillon.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-05 -- Recherche d'offres

### R-EF05-01 -- Consulter et rechercher les offres (EF-05)
Préalable : la filière de l'étudiant a deux offres publiées, de titres et de lieux différents, et une offre soumise ; une autre filière a une offre publiée.
Action    : consulter les offres, rechercher un mot du titre de la première offre, puis rechercher le lieu de la seconde.
Attendu   : seules les offres publiées de sa filière sont visibles ; chaque recherche affiche l'offre correspondante et pas l'autre.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-06 -- Candidature

### R-EF06-01 -- Candidater à une offre publiée (EF-06)
Préalable : une offre de la filière de l'étudiant est publiée ; il n'y a pas candidaté.
Action    : candidater avec une lettre de motivation ; puis se connecter avec un tuteur de l'entreprise.
Attendu   : l'étudiant voit sa candidature au statut « soumise » ; le tuteur la voit avec la lettre.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-EF06-02 -- Pas de seconde candidature à la même offre (EF-06)
Préalable : l'étudiant a une candidature soumise à une offre publiée.
Action    : tenter de candidater une seconde fois à cette offre.
Attendu   : la seconde candidature est impossible ou refusée ; l'étudiant n'a toujours qu'une candidature à cette offre.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-EF06-03 -- Pas de sixième candidature active (EF-06)
Préalable : six offres de la filière de l'étudiant sont publiées ; il a cinq candidatures au statut « soumise ».
Action    : tenter de candidater à la sixième offre.
Attendu   : la candidature est impossible ou refusée ; l'étudiant a toujours cinq candidatures.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-07 -- Traitement des candidatures

### R-EF07-01 -- Retenir et refuser une candidature (EF-07)
Préalable : des offres de l'entreprise du tuteur ont reçu deux candidatures au statut « soumise ».
Action    : passer les deux candidatures « en étude », puis retenir la première et refuser la seconde ; se connecter avec chaque étudiant concerné.
Attendu   : chaque changement est enregistré ; la première candidature est « retenue » et la seconde « refusée », pour le tuteur comme pour l'étudiant.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-08 -- Acceptation d'un stage

### R-EF08-01 -- Retrait automatique des autres candidatures (EF-08)
Préalable : l'étudiant a une candidature retenue, une candidature soumise et une candidature en étude, sur trois offres.
Action    : accepter la candidature retenue.
Attendu   : la candidature est acceptée et les deux autres sont retirées, sans autre action de l'étudiant.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-EF08-02 -- Offre pourvue quand tous les postes sont attribués (EF-08)
Préalable : l'offre X (1 poste, filière 1) et l'offre Y (2 postes, filière 2) sont publiées ; un étudiant de chaque filière a une candidature retenue à l'offre de sa filière.
Action    : accepter la candidature à X avec le premier étudiant et la candidature à Y avec le second ; consulter les deux offres avec leur tuteur.
Attendu   : X est pourvue ; Y, qui garde un poste libre, est toujours publiée.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-09 -- Retrait d'une candidature

### R-EF09-01 -- Retirer une candidature tant qu'elle n'est pas retenue (EF-09)
Préalable : l'étudiant a une candidature soumise, une candidature en étude et une candidature retenue, sur trois offres.
Action    : retirer la candidature soumise et la candidature en étude, puis tenter de retirer la candidature retenue.
Attendu   : les deux premières sont retirées ; le retrait de la troisième est impossible ou refusé et elle reste retenue.
Résultat  : A1 [x]  A2 [x]  B [x]

## EF-10 -- Tableau de bord

### R-EF10-01 -- Indicateurs de la filière (EF-10)
Préalable : le nombre d'étudiants de la filière est connu ; la filière a des offres dans au moins deux statuts, des candidatures et un étudiant ayant accepté un stage ; une autre filière a aussi une offre.
Action    : compter les offres de la filière par statut, leurs candidatures et les étudiants placés ; se connecter avec le responsable et ouvrir le tableau de bord.
Attendu   : le nombre d'offres par statut et le nombre de candidatures sont ceux de la filière ; le taux de placement est égal aux étudiants ayant accepté un stage divisés par les étudiants de la filière.
Résultat  : A1 [x]  A2 [x]  B [x]

## C-01 -- Date limite de candidature (demande de changement)

Scénarios ajoutés pour la demande de changement C-01 (`changement.md`) et gelés au tag `recette/v1.1`, avant toute
modification de A1 ou de B. Les scénarios précédents ne changent pas. Les règles d'exécution s'appliquent.

### R-C01-01 -- Date limite obligatoire et non passée (C-01, EF-03)
Préalable : aucun.
Action    : se connecter avec un tuteur, créer une offre sans date limite et la soumettre ; lui donner la date d'hier et la soumettre ; lui donner une date dans un mois et la soumettre.
Attendu   : les deux premières soumissions sont refusées et l'offre reste en brouillon ; la troisième réussit, et l'offre soumise montre la date limite saisie.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-C01-02 -- Offre échue fermée aux étudiants (C-01, EF-05, EF-06)
Préalable : une offre publiée de la filière de l'étudiant a une date limite passée ; l'étudiant n'y a pas candidaté.
Action    : se connecter avec l'étudiant, consulter les offres, chercher un mot de son titre, puis ouvrir son adresse et tenter d'y candidater ; se connecter avec le tuteur de l'offre, puis avec le responsable de la filière.
Attendu   : l'offre n'apparaît ni dans la liste ni dans la recherche, et la candidature est refusée ; le tuteur et le responsable voient l'offre et sa date limite.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-C01-03 -- Candidatures déjà déposées toujours traitées (C-01, EF-07, EF-08)
Préalable : une offre publiée a une date limite passée et une candidature soumise ou en étude.
Action    : se connecter avec le tuteur de l'offre et faire passer cette candidature à « retenue » ; se connecter avec l'étudiant concerné et l'accepter.
Attendu   : chaque changement est enregistré ; l'étudiant voit sa candidature, puis son stage accepté.
Résultat  : A1 [x]  A2 [x]  B [x]

### R-C01-04 -- Offre ouverte jusqu'à sa date limite (C-01, EF-05, EF-06)
Préalable : une offre publiée de la filière de l'étudiant a une date limite future ; l'étudiant n'y a pas candidaté.
Action    : se connecter avec l'étudiant, ouvrir l'offre et y candidater.
Attendu   : l'offre montre sa date limite et la candidature est acceptée.
Résultat  : A1 [x]  A2 [x]  B [x]
