package fr.stageflow.persistance;

import fr.stageflow.domaine.StatutOffre;

/** Le nombre d'offres d'un statut, compté en base. */
public interface NombreParStatut {

    StatutOffre getStatut();

    long getNombre();
}
