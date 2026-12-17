package fr.stageflow.persistance;

import fr.stageflow.domaine.Role;
import fr.stageflow.domaine.Utilisateur;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByIdentifiant(String identifiant);

    long countByRoleAndFiliereId(Role role, Long filiereId);

    /** Verrouille le compte jusqu'à la fin de la transaction : à appeler avant toute autre lecture de ce compte. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Utilisateur u WHERE u.id = :id")
    Optional<Utilisateur> findVerrouilleById(Long id);
}
