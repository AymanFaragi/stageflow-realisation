package fr.stageflow.repository;

import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByIdentifiant(String identifiant);

    long countByRoleAndFiliere(Role role, Filiere filiere);
}
