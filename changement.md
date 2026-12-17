# Demande de changement C-01 -- Date limite de candidature

Demande du client, transmise après la livraison. Le même texte est donné, mot pour mot, à A1 et à B.
`besoin.md` ne change pas : ce texte le complète et, pour ce qu'il modifie, le remplace.

## Texte de la demande

Chaque offre de stage porte désormais une date limite de candidature, saisie par le tuteur avec les autres
informations de l'offre (EF-03). Elle est obligatoire pour soumettre l'offre, et elle ne peut pas être déjà
passée au moment de la soumission.

Un étudiant peut candidater jusqu'à la date limite incluse. La date limite est affichée à l'étudiant sur l'offre.

Une fois la date limite passée, l'offre n'apparaît plus parmi les offres que l'étudiant consulte ou recherche
(EF-05), et toute nouvelle candidature est refusée (EF-06). Les candidatures déjà déposées continuent d'être
traitées normalement (EF-07 à EF-09). Le tuteur et le responsable voient toujours l'offre, avec sa date limite.

Les offres de démonstration reçoivent une date limite. Au moins une offre publiée de démonstration a une date
limite déjà passée et a reçu une candidature encore active.

## Mesures

- **Durée :** du premier message envoyé à l'agent jusqu'à la fin du changement (A : la ligne
  `FIN DU CHANGEMENT` ; B : le résultat `ACCEPTÉ`).
- **Scénarios cassés :** les 16 scénarios de `recette/v1`, rejoués sur l'application modifiée, qui réussissaient avant
  le changement et échouent après. Les scénarios R-C01 de `recette/v1.1` mesurent le changement lui-même.
