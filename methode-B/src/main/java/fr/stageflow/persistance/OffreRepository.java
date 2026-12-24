package fr.stageflow.persistance;

import fr.stageflow.domaine.Offre;
import fr.stageflow.domaine.StatutOffre;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface OffreRepository extends JpaRepository<Offre, Long> {

    /** L'entreprise est lue dans la même requête, pour ne pas en faire une par offre affichée. */
    @EntityGraph(attributePaths = "entreprise")
    List<Offre> findByFiliereIdAndStatut(Long filiereId, StatutOffre statut);

    /** Les offres d'une filière, sauf celles du statut donné, avec leur entreprise. */
    @EntityGraph(attributePaths = "entreprise")
    List<Offre> findByFiliereIdAndStatutNot(Long filiereId, StatutOffre statut);

    /** La filière est affichée pour chaque offre de la liste. */
    @EntityGraph(attributePaths = "filiere")
    List<Offre> findByEntrepriseId(Long entrepriseId);

    @EntityGraph(attributePaths = {"filiere", "entreprise", "historique.auteur"})
    Optional<Offre> findAvecHistoriqueById(Long id);

    /** Verrouille l'offre jusqu'à la fin de la transaction : à appeler avant toute autre lecture de cette offre. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Offre o WHERE o.id = :id")
    Optional<Offre> findVerrouilleeById(Long id);

    /** L'étudiant a-t-il candidaté à cette offre, quel que soit le statut de sa candidature ? */
    @Query("SELECT COUNT(c) > 0 FROM Candidature c WHERE c.offre.id = :offreId AND c.etudiant.id = :etudiantId")
    boolean aRecuLaCandidatureDe(Long offreId, Long etudiantId);

    /** Le nombre d'offres de la filière pour chaque statut présent ; un statut absent n'a aucune offre. */
    @Query("SELECT o.statut AS statut, COUNT(o) AS nombre FROM Offre o WHERE o.filiere.id = :filiereId"
            + " GROUP BY o.statut")
    List<NombreParStatut> compterParStatut(Long filiereId);

    /** Les postes attribués : le nombre de candidatures acceptées de l'offre. */
    @Query("SELECT COUNT(c) FROM Candidature c WHERE c.offre.id = :offreId"
            + " AND c.statut = fr.stageflow.domaine.StatutCandidature.ACCEPTEE")
    long compterPostesAttribues(Long offreId);
}
