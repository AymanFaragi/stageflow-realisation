package fr.stageflow.application;

import fr.stageflow.domaine.ContenuOffre;
import fr.stageflow.domaine.Offre;
import java.time.LocalDate;

/** Les valeurs d'un brouillon et la version lue, à renvoyer avec la modification (D-28). */
public record OffreAModifier(ContenuOffre contenu, LocalDate dateLimite, Long filiereId, long version) {

    OffreAModifier(Offre offre) {
        this(new ContenuOffre(offre.getTitre(), offre.getDescription(), offre.getDureeSemaines(), offre.getLieu(),
                offre.getNombrePostes()), offre.getDateLimite(), offre.getFiliere().getId(), offre.getVersion());
    }
}
