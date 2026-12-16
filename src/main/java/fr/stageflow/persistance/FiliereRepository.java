package fr.stageflow.persistance;

import fr.stageflow.domaine.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FiliereRepository extends JpaRepository<Filiere, Long> {
}
