package fr.stageflow.e2e;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Parcours P1, sans souris : chaque champ, lien et bouton est atteint avec la touche Tab. */
class ParcoursPublicationE2E extends SocleParcours {

    @Test
    @DisplayName("CA-03.1, CA-03.2 – T-03.18 : P1, de la création de l'offre à sa publication, au clavier")
    void publieApresUnRefus() {
        paulCreeEtSoumet();
        claireRefuse();
        paulLitLeMotifEtCorrige();
        clairePublie();
        linaTrouveLOffre();
    }
}
