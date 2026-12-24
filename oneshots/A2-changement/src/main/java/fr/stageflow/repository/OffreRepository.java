package fr.stageflow.repository;

import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface OffreRepository extends JpaRepository<Offre, Long> {

    List<Offre> findByEntrepriseOrderByDateCreationDesc(Entreprise entreprise);

    List<Offre> findByFiliereOrderByDateCreationDesc(Filiere filiere);

    long countByFiliereAndStatut(Filiere filiere, StatutOffre statut);

    /**
     * Recherche des offres d'une filière dans un statut donné, par mot-clé (titre ou description)
     * et par lieu ; un critère vide est ignoré. La comparaison ignore la casse. Les offres dont la
     * date limite de candidature est antérieure à {@code aujourdhui} sont exclues.
     */
    @Query("""
            select o from Offre o
            where o.filiere = :filiere and o.statut = :statut
              and (o.dateLimite is null or o.dateLimite >= :aujourdhui)
              and (:motCle = '' or lower(o.titre) like concat('%', :motCle, '%')
                   or lower(o.description) like concat('%', :motCle, '%'))
              and (:lieu = '' or lower(o.lieu) like concat('%', :lieu, '%'))
            order by o.dateCreation desc
            """)
    List<Offre> rechercher(@Param("filiere") Filiere filiere,
                           @Param("statut") StatutOffre statut,
                           @Param("motCle") String motCle,
                           @Param("lieu") String lieu,
                           @Param("aujourdhui") LocalDate aujourdhui);
}
