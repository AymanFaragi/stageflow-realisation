# Spécification de StageFlow Lite

Références : `besoin.md` (EF, RG, ENF), `projet.md` § 6 (décisions `D-xx`) et § 7 (changements `C-xx`).

## 1. Conventions de lecture

- **Tableau de cas :** un critère peut regrouper plusieurs cas qui ont la même issue. Chaque ligne est à tester.
- **403 :** l'accès est interdit. **404 :** l'objet n'existe pas. **Message :** l'action est refusée avec une
  explication. Dans les trois cas, aucune donnée ne change.
- **Historique :** chaque ligne indique l'auteur, la date et l'heure, l'ancien et le nouveau statut. La création
  donne la première ligne, avec « aucun » comme ancien statut.
- **Candidature active :** soumise, en étude ou retenue (D-04).

Les exemples utilisent ces personnes, toutes fictives :

| Rôle | Personnes |
|---|---|
| Étudiants | Lina Morel, Hugo Bernard, Inès Caron (Informatique) ; Sacha Petit (Gestion) |
| Tuteurs | Paul Garnier, Nadia Leroux (Novatek) ; Marc Dubreuil (Alizé Conseil) |
| Responsables | Claire Fontaine (Informatique) ; Yves Marchand (Gestion) |

## 2. User stories

## US-01 – Se connecter et chercher une offre de sa filière

En tant qu'étudiant, je veux me connecter et chercher parmi les offres publiées de ma filière, afin de savoir
quels stages sont encore ouverts.

- **Exigences :** EF-01, EF-02, EF-05 ; **décisions :** D-13, D-15, D-17, D-21
- **Priorité :** Must
- **Dépend de :** aucune

**CA-01.1 – Voir les offres ouvertes de sa filière**
- Étant donné l'application démarrée sans réglage, qui affiche dans la console les identifiants de démonstration
  et leur mot de passe, et des offres de tous les statuts en Informatique et en Gestion
- Quand Lina se connecte avec son identifiant et ce mot de passe
- Alors Lina voit toutes les offres publiées d'Informatique, et aucune offre de Gestion, en brouillon, soumise,
  ou pourvue sans que Lina y ait candidaté

**CA-01.2 – Chercher par mot-clé et par lieu**
- Étant donné trois offres publiées en Informatique : « Développeur Java » à Orléans, « Développeur web » à Tours
  et « Testeur logiciel » à Orléans, dont la description ne parle pas de développeur
- Quand Lina cherche le mot-clé « DEVELOPPEUR » et le lieu « orle »
- Alors seule l'offre « Développeur Java » est proposée ; un mot présent seulement dans la description d'une
  offre la fait aussi trouver

**CA-01.3 – Refuser un accès non autorisé**
- Étant donné l'une des situations du tableau
- Quand la personne fait la demande indiquée
- Alors elle n'obtient aucun contenu protégé et reçoit la réponse indiquée

| Situation et demande | Réponse |
|---|---|
| Connexion avec un mot de passe faux | Message « Identifiant ou mot de passe incorrect » |
| Connexion avec un identifiant inconnu | Le même message |
| Visiteur non connecté, offre publiée demandée par son adresse | Page de connexion |
| Lina demande une offre publiée de Gestion | 403 |
| Lina demande une offre d'Informatique en brouillon ou soumise | 403 |
| Lina demande une offre qui n'existe pas | 404 |

## US-02 – Rédiger et soumettre une offre

En tant que tuteur, je veux rédiger une offre puis la soumettre, afin qu'elle soit validée par le responsable de
la filière ciblée.

- **Exigences :** EF-02, EF-03, RG-01, RG-02 ; **décisions :** D-02, D-11, D-15, D-22
- **Priorité :** Must
- **Dépend de :** US-01

**CA-02.1 – Enregistrer un brouillon**
- Étant donné l'un des cas du tableau
- Quand le tuteur enregistre l'offre
- Alors l'offre appartient à Novatek, est en brouillon et contient les valeurs saisies

| Cas | Valeurs saisies |
|---|---|
| Paul crée une offre | « Développeur Java », une description, Informatique, 12 semaines, Orléans, 2 postes |
| Nadia modifie ce brouillon de Paul | Durée portée à 16 semaines |
| Paul crée une offre aux limites hautes | Titre de 150 caractères, lieu de 100, description de 5 000, 52 semaines, 50 postes |
| Paul crée une offre aux limites basses | 1 semaine, 1 poste |

**CA-02.2 – Soumettre une offre**
- Étant donné l'offre « Développeur Java » de Novatek, ciblant Informatique, en brouillon
- Quand Nadia la soumet
- Alors l'offre est soumise, et son historique indique Nadia, la date et l'heure, brouillon → soumise

**CA-02.3 – Refuser une offre invalide ou une action non autorisée**
- Étant donné l'une des situations du tableau
- Quand la personne fait l'action indiquée
- Alors rien n'est enregistré et la personne reçoit la réponse indiquée

| Situation et action | Réponse |
|---|---|
| Paul enregistre une offre dont un champ obligatoire est vide | Message sur ce champ |
| Titre de 151 caractères, lieu de 101 ou description de 5 001 | Message sur ce champ |
| Durée de 0 ou 53 semaines, 0 ou 51 postes | Message sur ce champ |
| Paul modifie une offre de Novatek soumise, publiée ou pourvue | Message |
| Marc lit, modifie ou soumet une offre de Novatek | 403 |
| Lina ou Claire crée une offre | 403 |

## US-03 – Publier ou refuser une offre

En tant que responsable de filière, je veux publier ou refuser les offres soumises à ma filière, afin que les
étudiants ne voient que des offres validées.

- **Exigences :** EF-02, EF-04, RG-01, RG-02 ; **décisions :** D-01, D-03, D-12, D-15, D-25
- **Priorité :** Must
- **Dépend de :** US-02

**CA-03.1 – Publier une offre soumise**
- Étant donné l'offre « Développeur Java », soumise à la filière Informatique
- Quand Claire la publie
- Alors l'offre est publiée, les étudiants d'Informatique la trouvent, et son historique indique Claire, la date
  et l'heure, soumise → publiée

**CA-03.2 – Refuser une offre avec un motif**
- Étant donné l'offre « Développeur Java », soumise à la filière Informatique
- Quand Claire la refuse avec le motif « Préciser les missions »
- Alors l'offre revient en brouillon, Paul et Nadia lisent le motif et peuvent la modifier, et son historique
  indique Claire, la date et l'heure, soumise → brouillon

**CA-03.3 – Refuser une décision invalide ou non autorisée**
- Étant donné l'une des situations du tableau
- Quand la personne fait l'action indiquée
- Alors le statut de l'offre ne change pas et la personne reçoit la réponse indiquée

| Situation et action | Réponse |
|---|---|
| Claire refuse une offre soumise sans motif, ou avec un motif de 1 001 caractères | Message sur le motif |
| Claire publie ou refuse une offre déjà publiée ou pourvue | Message |
| Claire lit ou publie une offre d'Informatique en brouillon | 403 |
| Yves lit, publie ou refuse une offre soumise à Informatique | 403 |
| Paul publie ou refuse sa propre offre soumise | 403 |
| Paul ou Claire cherche à supprimer, dépublier ou clore une offre publiée | Action inexistante |

## US-04 – Candidater à une offre

En tant qu'étudiant, je veux envoyer une candidature avec une lettre de motivation, afin de proposer mon profil à
l'entreprise.

- **Exigences :** EF-02, EF-06, RG-02, RG-03 ; **décisions :** D-04, D-05, D-15, D-16, D-22, D-26
- **Priorité :** Must
- **Dépend de :** US-01

**CA-04.1 – Envoyer une candidature**
- Étant donné Lina, avec 4 candidatures actives et une refusée, et l'offre « Développeur Java », publiée en
  Informatique, à laquelle Lina n'a jamais candidaté
- Quand Lina candidate avec une lettre de 5 000 caractères
- Alors la candidature est soumise et figure parmi celles de Lina, qui en a 5 actives, et son historique indique
  Lina, la date et l'heure, aucun → soumise

**CA-04.2 – Refuser une candidature non permise**
- Étant donné l'une des situations du tableau
- Quand Lina candidate
- Alors aucune candidature de trop n'est enregistrée et Lina reçoit la réponse indiquée

| Situation | Réponse |
|---|---|
| La lettre est vide ou compte 5 001 caractères | Message sur la lettre |
| Lina a déjà candidaté à cette offre, même si la candidature est retirée ou refusée | Message |
| Lina a déjà 5 candidatures actives | Message |
| L'offre, de sa filière, vient d'être pourvue | Message |
| L'offre est en brouillon ou soumise, ou publiée en Gestion | 403 |
| Lina envoie deux fois la même candidature au même instant | Une seule est enregistrée ; message pour l'autre |
| Lina, avec 4 actives, candidate à deux offres au même instant | Une seule est enregistrée ; message pour l'autre |

**CA-04.3 – Réserver une candidature à son auteur**
- Étant donné une candidature de Lina à une offre de Novatek
- Quand Hugo, Marc ou Claire demande cette candidature par son adresse
- Alors l'accès est refusé (403), et elle ne figure pas parmi les candidatures de Hugo

## US-05 – Traiter les candidatures reçues

En tant que tuteur, je veux étudier les candidatures reçues par mon entreprise et y répondre, afin de choisir les
stagiaires.

- **Exigences :** EF-02, EF-07, RG-02 ; **décisions :** D-09, D-10, D-11, D-15
- **Priorité :** Must
- **Dépend de :** US-02, US-04

**CA-05.1 – Faire avancer une candidature**
- Étant donné la candidature de Lina à une offre publiée par Paul pour Novatek, dont Nadia lit le nom et la lettre
- Quand Nadia fait l'un des passages du tableau
- Alors la candidature prend le nouveau statut, Lina le voit, et l'historique indique Nadia, la date et l'heure,
  l'ancien et le nouveau statut

| Ancien statut | Nouveau statut |
|---|---|
| soumise | en étude |
| en étude | retenue |
| en étude | refusée |

**CA-05.2 – Retenir plus de candidats que de postes**
- Étant donné une offre publiée d'un seul poste, pour laquelle Lina est déjà retenue et Hugo en étude
- Quand Paul retient Hugo
- Alors les deux candidatures sont retenues, l'offre reste publiée et aucun poste n'est attribué

**CA-05.3 – Refuser un passage interdit ou non autorisé**
- Étant donné l'une des situations du tableau, pour une candidature à une offre de Novatek
- Quand la personne fait l'action indiquée
- Alors la candidature garde son statut et la personne reçoit la réponse indiquée

| Situation et action | Réponse |
|---|---|
| Paul retient ou refuse une candidature soumise | Message |
| Paul change le statut d'une candidature retenue, acceptée, refusée ou retirée | Message |
| Marc met en étude, retient ou refuse la candidature | 403 |
| Lina ou Claire met en étude, retient ou refuse la candidature | 403 |

## US-06 – Accepter un stage

En tant qu'étudiant, je veux accepter une candidature retenue, afin d'obtenir le stage.

- **Exigences :** EF-02, EF-08, RG-01, RG-02 ; **décisions :** D-04, D-06, D-07, D-08, D-13, D-14, D-15, D-16, D-24
- **Priorité :** Must
- **Dépend de :** US-03, US-05

**CA-06.1 – Accepter et libérer ses autres candidatures**
- Étant donné Lina, retenue pour « Développeur Java » (2 postes, aucun attribué), avec trois autres candidatures :
  une soumise, une en étude et une retenue
- Quand Lina accepte « Développeur Java »
- Alors cette candidature est acceptée, 1 poste sur 2 est attribué et l'offre reste publiée ; les trois autres sont
  retirées, et leur historique indique Lina avec la mention « automatique »

**CA-06.2 – Attribuer le dernier poste**
- Étant donné une offre publiée d'un seul poste, pour laquelle Lina et Inès sont retenues et Hugo est en étude
- Quand Lina accepte
- Alors l'offre est pourvue ; les candidatures d'Inès et de Hugo sont refusées avec la mention « automatique » ;
  Inès et Hugo voient encore l'offre, les autres étudiants non ; dans les historiques, Paul lit le nom de Lina,
  tandis que Claire, Inès et Hugo lisent « un étudiant (automatique) »

**CA-06.3 – Refuser une acceptation ou une action incompatible**
- Étant donné l'une des situations du tableau
- Quand la personne fait l'action indiquée
- Alors aucun poste de trop n'est attribué et la personne reçoit la réponse indiquée

| Situation et action | Réponse |
|---|---|
| Lina accepte une candidature soumise, en étude, refusée ou retirée | Message |
| Lina, qui a déjà accepté un stage, candidate à une autre offre | Message |
| Hugo, Paul ou Claire accepte la candidature retenue de Lina | 403 |
| Lina et Inès acceptent le dernier poste au même instant | Une seule réussit ; message pour l'autre |

Dans le dernier cas, la candidature perdante est refusée automatiquement, et les autres candidatures de la
personne concernée ne changent pas.

## US-07 – Retirer une candidature

En tant qu'étudiant, je veux retirer une candidature qui n'est pas encore retenue, afin de pouvoir candidater
ailleurs.

- **Exigences :** EF-02, EF-09, RG-02 ; **décisions :** D-04, D-06, D-07, D-15, D-16
- **Priorité :** Should
- **Dépend de :** US-04, US-05, US-06

**CA-07.1 – Retirer une candidature non retenue**
- Étant donné Lina, avec 5 candidatures actives, dont une soumise et une en étude
- Quand Lina retire l'une de ces deux candidatures
- Alors elle est retirée, son historique indique Lina, la date et l'heure, l'ancien statut → retirée, et Lina, avec
  4 candidatures actives, peut de nouveau candidater à une autre offre

**CA-07.2 – Refuser un retrait non permis**
- Étant donné l'une des situations du tableau
- Quand la personne retire la candidature
- Alors la réponse est celle indiquée et le retrait n'a aucun effet

| Situation | Réponse |
|---|---|
| La candidature de Lina est retenue, acceptée, refusée ou déjà retirée | Message |
| Hugo ou Paul retire une candidature de Lina | 403 |
| Paul retient la candidature au même instant, et son action passe la première | Message ; elle reste retenue |

## US-08 – Suivre les indicateurs de sa filière

En tant que responsable de filière, je veux voir les indicateurs de ma filière, afin de suivre le placement des
étudiants.

- **Exigences :** EF-02, EF-10 ; **décisions :** D-12, D-15, D-20
- **Priorité :** Should
- **Dépend de :** US-03, US-06

**CA-08.1 – Lire les indicateurs de sa filière**
- Étant donné Informatique avec 3 étudiants, dont 1 a accepté un stage, 7 offres (2 en brouillon, 1 soumise,
  3 publiées, 1 pourvue) et 9 candidatures de tous statuts, et d'autres données en Gestion
- Quand Claire consulte le tableau de bord
- Alors Claire lit 2 offres en brouillon, 1 soumise, 3 publiées, 1 pourvue, 9 candidatures et un taux de placement
  de 33,3 %, sans aucune donnée de Gestion

**CA-08.2 – Afficher une filière sans données**
- Étant donné une filière sans offre ni candidature
- Quand son responsable consulte le tableau de bord
- Alors tous les nombres valent 0, et le taux vaut « – » si la filière n'a aucun étudiant, ou « 0,0 % » si elle
  en a mais qu'aucun n'a accepté de stage

**CA-08.3 – Réserver les indicateurs au responsable de la filière**
- Étant donné le tableau de bord d'Informatique
- Quand Lina, Paul ou Yves le demande
- Alors l'accès est refusé (403)

## US-09 – Respecter la date limite de candidature

En tant que tuteur, je veux fixer une date limite de candidature à mon offre, afin de ne plus recevoir de
candidatures après cette date.

- **Exigences :** C-01, EF-02, EF-03, EF-04, EF-05, EF-06, RG-03 ; **décisions :** D-02, D-13, D-15, D-26, D-34 à
  D-38
- **Priorité :** Must
- **Dépend de :** US-03, US-05

**CA-09.1 – Soumettre une offre avec sa date limite**
- Étant donné le 10 mars, à l'heure de Paris, et le brouillon « Développeur Java » de Novatek pour Informatique
- Quand Paul y saisit l'une des dates limites du tableau, puis la soumet
- Alors l'offre est soumise avec cette date limite ; une fois l'offre publiée par Claire, Lina lit cette date sur
  l'offre

| Date limite saisie |
|---|
| 10 mars, le jour même |
| 9 avril |

**CA-09.2 – Fermer l'offre aux nouvelles candidatures après sa date limite**
- Étant donné le 10 mars, et « Développeur Java », publiée pour Informatique avec une date limite au 9 mars, pour
  laquelle Lina a une candidature en étude et Hugo aucune
- Quand la personne fait la demande indiquée
- Alors elle reçoit la réponse indiquée, et aucune candidature n'est créée

| Personne et demande | Réponse |
|---|---|
| Hugo consulte la liste des offres, ou cherche le mot-clé « java » | « Développeur Java » n'y figure pas |
| Hugo demande l'offre par son adresse | 403 |
| Hugo candidate à l'offre | Message |
| Lina demande l'offre par son adresse | L'offre, avec sa date limite |
| Paul retient la candidature de Lina | Elle est retenue, comme pour toute offre publiée |
| Paul ou Claire consulte l'offre | L'offre, avec sa date limite |

Le même jour, avec une date limite au 10 mars, Hugo trouve l'offre et sa candidature est soumise.

**CA-09.3 – Refuser une date limite absente ou passée**
- Étant donné le 10 mars et l'une des situations du tableau
- Quand la personne fait l'action indiquée
- Alors le statut et la date limite de l'offre ne changent pas, et la personne reçoit la réponse indiquée

| Situation et action | Réponse |
|---|---|
| Paul soumet un brouillon sans date limite | Message sur la date limite |
| Paul soumet un brouillon dont la date limite est le 9 mars | Message sur la date limite |
| Claire publie une offre soumise dont la date limite est le 9 mars | Message |
| Paul change la date limite d'une offre soumise, publiée ou pourvue | Message |

Un brouillon s'enregistre sans date limite, ou avec une date passée (D-34) : le refus n'a lieu qu'à la soumission.

## 3. Matrice de couverture

| Référence | Stories | Critères |
|---|---|---|
| EF-01 | US-01 | CA-01.1, CA-01.3 |
| EF-02 | US-01 à US-09 | CA-01.3, CA-02.3, CA-03.3, CA-04.3, CA-05.3, CA-06.3, CA-07.2, CA-08.3, CA-09.2 |
| EF-03 | US-02, US-09 | CA-02.1, CA-02.2, CA-02.3, CA-09.1, CA-09.3 |
| EF-04 | US-03, US-09 | CA-03.1, CA-03.2, CA-03.3, CA-09.3 |
| EF-05 | US-01, US-09 | CA-01.1, CA-01.2, CA-09.2 |
| EF-06 | US-04, US-09 | CA-04.1, CA-04.2, CA-09.2 |
| EF-07 | US-05 | CA-05.1, CA-05.2, CA-05.3 |
| EF-08 | US-06 | CA-06.1, CA-06.2, CA-06.3 |
| EF-09 | US-07 | CA-07.1, CA-07.2 |
| EF-10 | US-08 | CA-08.1, CA-08.2, CA-08.3 |
| RG-01 | US-02, US-03, US-06 | CA-02.2, CA-02.3, CA-03.1, CA-03.2, CA-03.3, CA-06.2 |
| RG-02 | US-02 à US-07 | CA-02.2, CA-03.1, CA-03.2, CA-04.1, CA-05.1, CA-06.1, CA-06.2, CA-07.1 |
| RG-03 | US-04, US-09 | CA-04.1, CA-04.2, CA-09.2 |
| C-01 | US-09 | CA-09.1, CA-09.2, CA-09.3 |

## 4. Ordre des sprints

Un sprint par story, dans l'ordre US-01 à US-09.

- **US-01** met en place le projet, la sécurité et les données fictives, et permet déjà de chercher une offre.
- **US-02 à US-06** suivent la vie d'une offre, puis d'une candidature : chaque story crée les données dont la
  suivante a besoin.
- **US-07 et US-08** viennent après les stories Must. « Should » signifie « à faire en dernier » : le client
  demande aussi ces deux fonctions.
- **US-09** réalise le changement C-01, demandé après la livraison. Elle vient donc en dernier, bien que Must. La
  spécification compte ainsi 9 stories, une de plus que les 6 à 8 prévues par la méthode : c'est la conséquence
  du changement, acceptée par le binôme.

Chaque sprint ajoute les données de démonstration dont ses critères ont besoin. US-01 est la story la plus
chargée : si elle menace de dépasser 3 heures, l'agent le signale dans son plan d'implémentation.

## 5. Parcours de bout en bout

**P1 – De l'offre à sa publication (disponible après US-03)**
1. Paul crée « Développeur Java » pour Informatique, avec une date limite dans 30 jours (depuis US-09), et la
   soumet.
2. Claire la refuse avec le motif « Préciser les missions ».
3. Paul lit le motif, corrige la description et soumet à nouveau.
4. Claire la publie.
5. Lina la trouve en cherchant « java » à « Orléans ».

**P2 – De la candidature au placement (disponible après US-06, étape 5 après US-08)**
1. Lina candidate à « Développeur Java » (1 poste) et à « Testeur logiciel ».
2. Paul met la première candidature en étude, puis la retient.
3. Lina l'accepte.
4. L'offre est pourvue et la candidature à « Testeur logiciel » est retirée.
5. Claire voit une offre pourvue de plus et un taux de placement en hausse.

## 6. Vérification des exigences non fonctionnelles

| Exigence | Vérification | Quand |
|---|---|---|
| ENF-01, droits | Tests d'intégration : chaque 403 des critères est demandé directement au serveur, sans l'interface | Chaque sprint |
| ENF-01, secrets | Recherche de secrets dans les fichiers versionnés ; test que les mots de passe stockés sont hachés | Chaque sprint |
| ENF-01, mot de passe de démonstration (D-17) | Deux démarrages donnent deux mots de passe ; la variable `STAGEFLOW_DEMO_PASSWORD` le fixe | US-01 |
| ENF-02, quality gate (D-18) | Analyse SonarQube : la gate est passée sur le nouveau code | Chaque sprint |
| ENF-02, couverture (D-19) | Rapport JaCoCo : au moins 60 % des lignes des classes métier | Chaque sprint |
| ENF-03, démarrage (D-23) | Dans un clone neuf, la seule commande `./mvnw spring-boot:run`, puis connexion avec chaque rôle | US-01 et clôture |
| ENF-04, français | Relecture des textes et des messages, y compris les pages 403 et 404 | Chaque sprint |
| ENF-04, clavier | P1 et P2 faits sans souris, focus toujours visible ; P1 et P2 automatisés au clavier | Chaque sprint concerné |
