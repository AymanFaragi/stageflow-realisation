package fr.stageflow.repository;

import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.TypeEntite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueStatutRepository extends JpaRepository<HistoriqueStatut, Long> {

    List<HistoriqueStatut> findByTypeEntiteAndEntiteIdOrderByDateChangementAscIdAsc(TypeEntite typeEntite, Long entiteId);
}
