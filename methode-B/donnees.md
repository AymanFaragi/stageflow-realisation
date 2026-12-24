# Données de StageFlow Lite

Références : `besoin.md` (EF, RG), `specification.md` (critères `CA-xx`) et `projet.md` § 6 (décisions `D-xx`) et
§ 7 (changements `C-xx`).

## 1. Entités

Chaque table a une clé `id` (entier long, généré). Sauf mention contraire, tout attribut est obligatoire, et un
texte obligatoire contient au moins un caractère autre qu'un espace. Les longueurs sont des maximums.

**Filière** (`filiere`) et **Entreprise** (`entreprise`)

| Attribut | Type | Règles |
|---|---|---|
| `nom` | texte, 100 | unique |

**Utilisateur** (`utilisateur`)

| Attribut | Type | Règles |
|---|---|---|
| `identifiant` | texte, 50 | unique, en minuscules |
| `prenom`, `nom` | texte, 50 chacun | fictifs |
| `mot_de_passe_hache` | texte, 100 | jamais en clair, jamais affiché |
| `role` | énumération | `ETUDIANT`, `TUTEUR`, `RESPONSABLE` |
| `filiere_id` | vers Filière | obligatoire pour un étudiant ou un responsable, vide pour un tuteur |
| `entreprise_id` | vers Entreprise | obligatoire pour un tuteur, vide pour les autres |

**Offre** (`offre`)

| Attribut | Type | Règles (D-22) |
|---|---|---|
| `titre` | texte, 150 | – |
| `description` | texte, 5 000 | – |
| `duree_semaines` | entier | de 1 à 52 |
| `lieu` | texte, 100 | – |
| `nombre_postes` | entier | de 1 à 50 |
| `date_limite` | date, sans heure | dernier jour de candidature (C-01) ; facultative en brouillon seulement, et pas encore passée à la soumission ni à la publication (D-34, D-35) |
| `statut` | énumération | `BROUILLON`, `SOUMISE`, `PUBLIEE`, `POURVUE` |
| `filiere_id` | vers Filière | filière ciblée |
| `entreprise_id` | vers Entreprise | celle du tuteur qui crée l'offre ; ne change jamais |
| `version` | entier | augmente à chaque modification (D-28) |

**Candidature** (`candidature`)

| Attribut | Type | Règles |
|---|---|---|
| `etudiant_id` | vers Utilisateur | de rôle `ETUDIANT` |
| `offre_id` | vers Offre | le couple (`etudiant_id`, `offre_id`) est unique (D-05) |
| `lettre` | texte, 5 000 | ne change jamais après l'envoi |
| `statut` | énumération | `SOUMISE`, `EN_ETUDE`, `RETENUE`, `ACCEPTEE`, `REFUSEE`, `RETIREE` |

**Changement d'offre** (`changement_offre`) et **Changement de candidature** (`changement_candidature`)

| Attribut | Type | Règles |
|---|---|---|
| `offre_id` ou `candidature_id` | vers l'objet concerné | – |
| `auteur_id` | vers Utilisateur | l'utilisateur qui a déclenché le changement (D-14) |
| `date_heure` | instant | en temps universel, affiché à l'heure de Paris (D-29) |
| `ancien_statut` | énumération de l'objet | vide pour la création seulement, affiché « aucun » |
| `nouveau_statut` | énumération de l'objet | différent de l'ancien |
| `automatique` | booléen | vrai si le changement est la conséquence d'une autre action |
| `motif` (offre seulement) | texte, 1 000 | obligatoire pour soumise → brouillon, vide sinon (D-25) |

Une ligne d'historique n'est jamais modifiée ni supprimée. Le motif affiché sur un brouillon est celui de son
dernier refus. Aucune offre ni candidature n'est supprimée (D-03).

**Ce que chacun lit dans un historique accessible**

| Lecteur | Auteur étudiant | Motif de refus (D-27) |
|---|---|---|
| Tuteur de l'entreprise | Son nom | Oui |
| Responsable de la filière (offres seulement) | « un étudiant » (D-24) | Oui |
| Étudiant | Son propre nom, ou « un étudiant » pour un autre (D-14) | Non |

Les noms des tuteurs et des responsables sont visibles par tous ces lecteurs. La mention « (automatique) »
s'ajoute à l'auteur quand elle s'applique.

## 2. Relations

```mermaid
erDiagram
    FILIERE |o--o{ UTILISATEUR : "rattache (étudiant, responsable)"
    ENTREPRISE |o--o{ UTILISATEUR : "emploie (tuteur)"
    FILIERE ||--o{ OFFRE : "est ciblée par"
    ENTREPRISE ||--o{ OFFRE : "propose"
    UTILISATEUR ||--o{ CANDIDATURE : "envoie (étudiant)"
    OFFRE ||--o{ CANDIDATURE : "reçoit"
    OFFRE ||--|{ CHANGEMENT_OFFRE : "a pour historique"
    CANDIDATURE ||--|{ CHANGEMENT_CANDIDATURE : "a pour historique"
    UTILISATEUR ||--o{ CHANGEMENT_OFFRE : "est auteur de"
    UTILISATEUR ||--o{ CHANGEMENT_CANDIDATURE : "est auteur de"
```

## 3. Cycles de vie

Tout passage absent de ces tableaux est interdit. Chaque passage ajoute une ligne d'historique, dans la même
transaction. « Auto » : la ligne porte la mention « automatique ».

**Offre**

| De | Vers | Acteur | Condition | Effets sur les autres données | Auto |
|---|---|---|---|---|---|
| aucun | brouillon | Tuteur | Champs valides | – | Non |
| brouillon | soumise | Tuteur de l'entreprise | Date limite présente et pas encore passée (D-34) | – | Non |
| soumise | publiée | Responsable de la filière ciblée | Date limite pas encore passée (D-35) | – | Non |
| soumise | brouillon | Responsable de la filière ciblée | Motif de 1 à 1 000 caractères (D-01, D-25) | – | Non |
| publiée | pourvue | Étudiant, par son acceptation | Le dernier poste est attribué | Les autres candidatures actives de l'offre deviennent refusées (D-08) | Oui |

Le contenu d'une offre, date limite comprise, n'est modifiable qu'en brouillon (D-02). Le passage de la date limite
ne change pas le statut et n'ajoute aucune ligne d'historique : une offre publiée dont la date limite est passée reste
publiée, mais n'accepte plus de candidature (C-01).

**Candidature**

| De | Vers | Acteur | Condition | Effets sur les autres données | Auto |
|---|---|---|---|---|---|
| aucun | soumise | Étudiant | Offre publiée de sa filière (RG-03), dont la date limite n'est pas passée (D-36), pas encore de candidature à cette offre, moins de 5 actives, aucun stage accepté | – | Non |
| soumise | en étude | Tuteur de l'entreprise | – | – | Non |
| en étude | retenue | Tuteur de l'entreprise | – (le nombre de postes ne limite pas, D-09) | – | Non |
| en étude | refusée | Tuteur de l'entreprise | – | – | Non |
| retenue | acceptée | Son étudiant | Offre publiée, un poste libre, aucun stage accepté | Ses autres candidatures actives deviennent retirées (D-07) ; si c'était le dernier poste, l'offre devient pourvue | Non |
| soumise, en étude | retirée | Son étudiant | – | – | Non |
| soumise, en étude, retenue | retirée | Son étudiant, en acceptant un autre stage | – | – | Oui |
| soumise, en étude, retenue | refusée | Un autre étudiant, en prenant le dernier poste | – | – | Oui |

Acceptée, refusée et retirée sont des statuts finaux (D-04).

## 4. Invariants

**Garantis par une contrainte en base**

| N° | Toujours vrai | Contrainte |
|---|---|---|
| I-01 | Deux comptes n'ont pas le même identifiant | Unicité de `identifiant` |
| I-02 | Un tuteur a une entreprise et pas de filière ; un étudiant ou un responsable, l'inverse | `CHECK` sur le rôle |
| I-03 | Un étudiant a une seule candidature par offre | Unicité de (`etudiant_id`, `offre_id`) |
| I-04 | Durée de 1 à 52, postes de 1 à 50, longueurs respectées, champs obligatoires présents | `CHECK`, longueurs, `NOT NULL` |
| I-05 | Un motif existe si, et seulement si, le changement est soumise → brouillon | `CHECK` |
| I-13 | Une offre hors brouillon a une date limite (D-34) | `CHECK` sur le statut |

Les règles d'I-04 sont aussi vérifiées avant l'enregistrement, pour afficher un message sur le champ.

**Garantis par une règle métier sous verrou**

| N° | Toujours vrai | Lignes verrouillées |
|---|---|---|
| I-06 | Un étudiant a au plus 5 candidatures actives | L'étudiant |
| I-07 | Un étudiant a au plus une candidature acceptée, et alors aucune active | L'étudiant, puis ses candidatures |
| I-08 | Une offre n'a jamais plus de candidatures acceptées que de postes | L'offre |
| I-09 | Une offre est pourvue si, et seulement si, tous ses postes sont attribués ; elle n'a alors aucune candidature active | L'offre, puis ses candidatures |
| I-10 | Une candidature naît sur une offre publiée, de la filière de l'étudiant, au plus tard le jour de sa date limite | L'offre |
| I-11 | Le statut d'un objet est le nouveau statut de sa dernière ligne d'historique | L'objet qui change |
| I-12 | Une offre hors brouillon garde son contenu, et aucune modification n'en écrase une autre sans prévenir (D-28) | L'offre, avec comparaison de `version` |

**Actions simultanées (D-16)**

| Action | Verrous, dans cet ordre |
|---|---|
| Candidater | Étudiant, offre |
| Accepter | Étudiant, offre, puis ses autres candidatures et celles de l'offre, ensemble, par `id` croissant |
| Mettre en étude, retenir, refuser, retirer une candidature | La candidature |
| Modifier, soumettre, publier, refuser une offre | L'offre |

1. Les verrous sont pris en base, au début de la transaction, et toujours dans cet ordre.
2. Les conditions sont vérifiées **après** les verrous, sur des données relues.
3. Un effet automatique ne touche que les candidatures encore actives après cette relecture.
4. Si la base refuse l'action (doublon, attente trop longue), tout est annulé et l'utilisateur reçoit un message.

Le comportement de H2 avec ces verrous n'est pas encore vérifié : des tests simultanés le feront dans US-04 et US-06.

## 5. Indicateurs et valeurs calculées

Aucune de ces valeurs n'est stockée.

| Valeur | Formule | Sans donnée |
|---|---|---|
| Postes attribués d'une offre | Nombre de ses candidatures acceptées | 0 |
| Date limite passée d'une offre | Sa date limite précède la date du jour à l'heure de Paris (D-37) | Non passée, pour un brouillon sans date limite |
| Candidatures actives d'un étudiant | Nombre de ses candidatures soumises, en étude ou retenues | 0 |
| Offres par statut d'une filière | Nombre d'offres ciblant la filière, pour chacun des quatre statuts | 0 pour chaque statut |
| Candidatures d'une filière | Nombre de candidatures, de tout statut, aux offres ciblant la filière (D-20) | 0 |
| Taux de placement d'une filière | 100 × étudiants de la filière ayant une candidature acceptée ÷ étudiants de la filière, arrondi au dixième le plus proche (0,05 vers le haut) | « – » sans étudiant ; « 0,0 % » si aucun n'est placé |

## 6. Données de démonstration

Elles sont fictives et recréées à chaque démarrage (D-23). Tous les comptes partagent le mot de passe de
démonstration, aléatoire ou fixé par variable (D-17) : il ne figure dans aucun fichier.

**Comptes**

| Identifiant | Personne | Rôle | Rattachement |
|---|---|---|---|
| `lina.morel` | Lina Morel | Étudiant | Informatique |
| `hugo.bernard` | Hugo Bernard | Étudiant | Informatique |
| `ines.caron` | Inès Caron | Étudiant | Informatique |
| `noe.lambert` | Noé Lambert | Étudiant | Informatique |
| `sacha.petit` | Sacha Petit | Étudiant | Gestion |
| `paul.garnier` | Paul Garnier | Tuteur | Novatek |
| `nadia.leroux` | Nadia Leroux | Tuteur | Novatek |
| `marc.dubreuil` | Marc Dubreuil | Tuteur | Alizé Conseil |
| `claire.fontaine` | Claire Fontaine | Responsable | Informatique |
| `yves.marchand` | Yves Marchand | Responsable | Gestion |

**Offres**

| N° | Titre | Entreprise | Filière | Lieu | Semaines | Postes | Statut | Date limite |
|---|---|---|---|---|---|---|---|---|
| O1 | Développeur web | Novatek | Informatique | Tours | 12 | 2 | publiée | J+30 |
| O2 | Testeur logiciel | Novatek | Informatique | Orléans | 10 | 1 | publiée | J+20 |
| O3 | Administrateur réseau | Alizé Conseil | Informatique | Blois | 16 | 1 | publiée | J−1, passée |
| O4 | Analyste de données | Alizé Conseil | Informatique | Orléans | 24 | 3 | publiée | J+45 |
| O5 | Intégrateur web | Novatek | Informatique | Bourges | 8 | 1 | publiée | J+15 |
| O6 | Support technique | Novatek | Informatique | Orléans | 12 | 1 | pourvue | J+30 |
| O7 | Développeur mobile | Alizé Conseil | Informatique | Tours | 20 | 2 | soumise | J+60 |
| O8 | Architecte cloud | Novatek | Informatique | Orléans | 24 | 1 | brouillon | J+40 |
| O9 | Assistanat comptable | Alizé Conseil | Gestion | Blois | 8 | 1 | publiée | J+30 |
| O10 | Contrôle de gestion | Novatek | Gestion | Tours | 16 | 1 | soumise | J+50 |

- J est le jour du démarrage, à l'heure de Paris (D-37) : les dates limites sont recalculées à chaque démarrage.
  Chaque soumission et chaque publication de l'historique a lieu avant la date limite de son offre.
- O3 a une date limite passée et reçoit encore une candidature active, celle d'Inès, en étude (C-01). Un étudiant
  d'Informatique voit donc 4 offres publiées : O1, O2, O4 et O5.
- O8 a été soumise, puis refusée par Claire avec le motif « Préciser les missions confiées ».
- « Développeur Java » n'y figure pas : le parcours P1 la crée avec 1 poste, et P2 continue avec elle. Aucune
  description de démonstration ne contient le mot « Java ».

**Candidatures**

| Étudiant | Offre | Statut | Dernier changement |
|---|---|---|---|
| Inès | O1 | retenue | Par Nadia |
| Inès | O2 | soumise | Par Inès |
| Inès | O3 | en étude | Par Marc |
| Inès | O4 | soumise | Par Inès |
| Inès | O5 | en étude | Par Paul |
| Hugo | O4 | retirée | Par Hugo |
| Hugo | O5 | refusée | Par Paul |
| Hugo | O6 | refusée | Par Noé (automatique) |
| Noé | O1 | retirée | Par Noé (automatique) |
| Noé | O6 | acceptée | Par Noé |
| Sacha | O9 | soumise | Par Sacha |

Lina n'a aucune candidature, pour dérouler P2. Inès en a 5 actives, pour constater la limite.

**Historique :** il contient toutes les étapes menant à chaque statut, dans un ordre possible, avec des dates
situées dans les 30 jours avant le démarrage.

**Tableaux de bord attendus au démarrage**

| Filière | Brouillon | Soumise | Publiée | Pourvue | Candidatures | Taux de placement |
|---|---|---|---|---|---|---|
| Informatique | 1 | 1 | 5 | 1 | 10 | 25,0 % (1 sur 4) |
| Gestion | 0 | 1 | 1 | 0 | 1 | 0,0 % (0 sur 1) |

**Refus à constater :** Lina demande O9 (autre filière), O7 (soumise) ou O3 (date limite passée, sans candidature de
sa part) ; Marc demande O1 (autre entreprise) ; Yves demande O7 (autre filière) ; Claire demande O8 (brouillon).
Chaque demande donne 403. Lina qui candidate à O3 reçoit un message (D-36).

**Mise en place :** chaque sprint ajoute les données dont il a besoin. Avant US-06, O6 est pourvue sans candidature
acceptée : I-09 n'est vrai pour les données de démonstration qu'à partir de US-06.
