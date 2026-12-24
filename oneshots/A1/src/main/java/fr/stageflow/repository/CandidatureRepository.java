package fr.stageflow.repository;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    boolean existsByOffreAndEtudiant(Offre offre, Utilisateur etudiant);

    Optional<Candidature> findByOffreAndEtudiant(Offre offre, Utilisateur etudiant);

    long countByEtudiantAndStatutIn(Utilisateur etudiant, Collection<StatutCandidature> statuts);

    boolean existsByEtudiantAndStatut(Utilisateur etudiant, StatutCandidature statut);

    List<Candidature> findByEtudiantOrderByDateCandidatureDescIdDesc(Utilisateur etudiant);

    List<Candidature> findByEtudiantAndStatutIn(Utilisateur etudiant, Collection<StatutCandidature> statuts);

    List<Candidature> findByOffreOrderByDateCandidatureAscIdAsc(Offre offre);

    List<Candidature> findByOffreAndStatutIn(Offre offre, Collection<StatutCandidature> statuts);

    long countByOffreFiliere(Filiere filiere);

    long countByOffreFiliereAndStatut(Filiere filiere, StatutCandidature statut);

    /** Nombre d'étudiants distincts de la filière ayant accepté un stage. */
    @Query("""
            select count(distinct c.etudiant) from Candidature c
            where c.statut = fr.stageflow.domain.StatutCandidature.ACCEPTEE
              and c.etudiant.filiere = :filiere
            """)
    long compterEtudiantsPlaces(@Param("filiere") Filiere filiere);
}
