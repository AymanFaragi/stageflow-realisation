package fr.stageflow.persistance;

import fr.stageflow.domaine.Candidature;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByEtudiantId(Long etudiantId);

    /** Les plus récentes d'abord. L'offre et l'entreprise sont affichées pour chaque candidature. */
    @EntityGraph(attributePaths = "offre.entreprise")
    List<Candidature> findAvecOffreByEtudiantIdOrderByIdDesc(Long etudiantId);

    @EntityGraph(attributePaths = {"offre.entreprise", "historique.auteur"})
    Optional<Candidature> findAvecHistoriqueById(Long id);
}
