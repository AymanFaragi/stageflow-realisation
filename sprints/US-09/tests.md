# US-09 – Plan de tests

| Test | Type | Critère | Situation | Résultat attendu |
|---|---|---|---|---|
| T-09.1 | unitaire | CA-09.1 | Le 10 mars, brouillon daté du 10 mars, puis du 9 avril, soumis | Soumis, date gardée (limite juste après) |
| T-09.2 | unitaire | CA-09.3 | Le 10 mars, brouillon sans date, puis daté du 9 mars, soumis | Message sur la date, brouillon inchangé (limite juste avant) |
| T-09.3 | unitaire | CA-09.3 | Brouillon créé sans date, modifié au 9 mars, puis sans date | Enregistré (D-34) |
| T-09.4 | unitaire | CA-09.3 | Le 10 mars, publication d'une offre datée du 9 mars, puis du 10 mars | Message, toujours soumise, refus possible ; puis publiée |
| T-09.5 | unitaire | CA-09.2 | Candidature le 10 mars à une offre du 9 mars, puis du 10 mars ; une candidature retenue après la date | Message ; soumise ; retenue |
| T-09.6 | unitaire | CA-09.2 | Jour à Paris de 22:59:59Z et 23:00Z (hiver), 21:59:59Z et 22:00Z (été) | Le jour change à minuit, heure de Paris (D-37) |
| T-09.7 | unitaire | CA-09.2 | Service : recherche « java » ; consultation d'une offre du 9 mars | Seule l'offre du 10 mars ; 403 sans candidature, lisible avec |
| T-09.8 | intégration | CA-09.1 | Paul saisit le 10 mars ou le 9 avril, soumet ; Claire publie | Lina lit « 10/03/2027 » ou « 09/04/2027 » |
| T-09.9 | intégration | CA-09.2 | Offre du 9 mars, Lina en étude | Hugo : absente de la liste et de la recherche, 403, message sans candidature ; Lina, Paul, Claire lisent la date ; Paul retient Lina |
| T-09.10 | intégration | CA-09.2 | Offre du 10 mars | Hugo la trouve, sa candidature est soumise |
| T-09.11 | intégration | CA-09.3 | Soumission sans date ou au 9 mars ; publication au 9 mars ; date changée hors brouillon | Message, base inchangée |
| T-09.12 | intégration | CA-09.3 | Brouillon sans date, puis au 9 mars ; date mal formée | Enregistré, « Non fixée » ; message sur le champ, saisie gardée |
| T-09.13 | intégration | CA-09.1, CA-09.3 | Anonyme ; Lina (mauvais rôle) ; Marc et Yves (ressource d'autrui) | Connexion ; 403 ; 403, base inchangée |
| T-09.14 | intégration | CA-09.3 | Passage en base d'une offre sans date hors brouillon | Refusé par la contrainte I-13 |
| T-09.15 | intégration | CA-09.2 | Données de démonstration | Dates de J+15 à J+60, O3 à J−1 ; historique avant la date ; Lina voit 4 offres, 403 et message sur O3 ; Inès lit O3 |
| T-09.16 | bout en bout | CA-09.1 | P1, étape 1 au clavier : date à J+30 ; étape 5 | Lina lit la date sur l'offre |

- **Données utilisées :** `JeuDeDonnees` (dates à J+30 depuis l'horloge, nouvelles aides avec une date choisie) ;
  `SocleDateLimite` fixe l'horloge au 10 mars 2027 à 12 h, heure de Paris ; T-09.15 et T-09.16 lisent les données de
  démonstration.
- **Classes :** `DateLimiteTest`, `DateLimiteServiceTest`, `DateLimiteIT`, `AccesDateLimiteIT`,
  `DateLimiteDemonstrationIT` ; T-09.16 complète `SocleParcours` (Q1 b).
- **Tests existants complétés (décisions d'AF) :** T-02.3, l'aide `soumise()` d'`OffreTest` (T-03.1 à T-03.4) et T-03.5
  reçoivent une date limite au brouillon, sans changement des résultats attendus.
- **Non testé automatiquement :** l'aspect du champ date et le focus visible, vérifiés dans l'interface.
- **Commande :** `./mvnw clean verify`
