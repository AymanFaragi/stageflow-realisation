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

    List<Offre> findByEntrepriseOrderByDateCreationDescIdDesc(Entreprise entreprise);

    List<Offre> findByFiliereOrderByDateCreationDescIdDesc(Filiere filiere);

    List<Offre> findByFiliereAndStatutOrderByDateCreationDescIdDesc(Filiere filiere, StatutOffre statut);

    long countByFiliereAndStatut(Filiere filiere, StatutOffre statut);

    /**
     * Recherche des offres d'une filière et d'un statut donnés. Les motifs sont attendus en
     * minuscules, déjà échappés et entourés de « % » (« % » seul désactive le critère).
     * Les offres dont la date limite de candidature est antérieure à {@code aujourdhui} sont exclues
     * (une date limite vide ne restreint pas la visibilité).
     */
    @Query("""
            select o from Offre o
            where o.filiere = :filiere and o.statut = :statut
              and (lower(o.titre) like :motCle escape '\\'
                   or lower(o.description) like :motCle escape '\\')
              and lower(o.lieu) like :lieu escape '\\'
              and (o.dateLimite is null or o.dateLimite >= :aujourdhui)
            order by o.dateCreation desc, o.id desc
            """)
    List<Offre> rechercher(@Param("filiere") Filiere filiere,
                           @Param("statut") StatutOffre statut,
                           @Param("motCle") String motCle,
                           @Param("lieu") String lieu,
                           @Param("aujourdhui") LocalDate aujourdhui);
}
