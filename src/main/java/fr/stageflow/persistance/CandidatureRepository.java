package fr.stageflow.persistance;

import fr.stageflow.domaine.Candidature;
import fr.stageflow.domaine.StatutCandidature;
import jakarta.persistence.LockModeType;
import java.util.Collection;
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

    List<Candidature> findByOffreId(Long offreId);

    /** Les candidatures de tout statut aux offres de la filière (D-20). */
    long countByOffreFiliereId(Long filiereId);

    /** Les étudiants de la filière qui ont une candidature acceptée. */
    @Query("SELECT COUNT(DISTINCT c.etudiant.id) FROM Candidature c WHERE c.etudiant.filiere.id = :filiereId"
            + " AND c.statut = fr.stageflow.domaine.StatutCandidature.ACCEPTEE")
    long compterEtudiantsPlaces(Long filiereId);

    @Query("SELECT c.offre.id AS offreId, c.etudiant.id AS etudiantId FROM Candidature c WHERE c.id = :id")
    Optional<ReferencesCandidature> findReferencesById(Long id);

    /**
     * Les id à verrouiller pour une acceptation : la candidature, puis les candidatures actives de l'étudiant et
     * celles de l'offre, par id croissant. Seuls les id sont lus : aucune entité n'est chargée avant son verrou.
     */
    @Query("""
            SELECT c.id FROM Candidature c
            WHERE c.id = :id
               OR (c.statut IN :actifs AND (c.etudiant.id = :etudiantId OR c.offre.id = :offreId))
            ORDER BY c.id""")
    List<Long> findIdsAVerrouiller(Long id, Long etudiantId, Long offreId, Collection<StatutCandidature> actifs);
}
