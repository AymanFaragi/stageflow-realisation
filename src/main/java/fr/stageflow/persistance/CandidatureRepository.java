package fr.stageflow.persistance;

import fr.stageflow.domaine.Candidature;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    List<Candidature> findByEtudiantId(Long etudiantId);

    /** Les plus récentes d'abord. L'offre et l'entreprise sont affichées pour chaque candidature. */
    @EntityGraph(attributePaths = "offre.entreprise")
    List<Candidature> findAvecOffreByEtudiantIdOrderByIdDesc(Long etudiantId);

    @EntityGraph(attributePaths = {"offre.entreprise", "historique.auteur"})
    Optional<Candidature> findAvecHistoriqueById(Long id);

    /** Les candidatures reçues par une offre, des plus anciennes aux plus récentes, avec leur étudiant. */
    @EntityGraph(attributePaths = {"etudiant", "historique"})
    List<Candidature> findAvecEtudiantByOffreIdOrderById(Long offreId);

    /** Verrouille la candidature jusqu'à la fin de la transaction : à appeler avant toute autre lecture d'elle. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Candidature c WHERE c.id = :id")
    Optional<Candidature> findVerrouilleeById(Long id);
}
