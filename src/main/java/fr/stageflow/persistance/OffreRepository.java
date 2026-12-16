package fr.stageflow.persistance;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutOffre;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OffreRepository extends JpaRepository<Offre, Long> {

    /** L'entreprise est lue dans la même requête, pour ne pas en faire une par offre affichée. */
    @EntityGraph(attributePaths = "entreprise")
    List<Offre> findByFiliereIdAndStatut(Long filiereId, StatutOffre statut);
}
