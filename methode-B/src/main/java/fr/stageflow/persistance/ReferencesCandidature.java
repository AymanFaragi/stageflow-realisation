package fr.stageflow.persistance;

/** Les seuls identifiants de l'offre et de l'étudiant d'une candidature, lus sans charger ni verrouiller l'entité. */
public interface ReferencesCandidature {

    Long getOffreId();

    Long getEtudiantId();
}
