package fr.stageflow.repository;

import fr.stageflow.domain.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FiliereRepository extends JpaRepository<Filiere, Long> {

    Optional<Filiere> findByCode(String code);

    List<Filiere> findAllByOrderByNomAsc();
}
