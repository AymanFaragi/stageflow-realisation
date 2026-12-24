package fr.stageflow.service;

import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Role;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.CandidatureRepository;
import fr.stageflow.repository.OffreRepository;
import fr.stageflow.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;

/**
 * Calcul du tableau de bord du responsable de filière (EF-10).
 */
@Service
@Transactional(readOnly = true)
public class TableauDeBordService {

    private final OffreRepository offres;
    private final CandidatureRepository candidatures;
    private final UtilisateurRepository utilisateurs;
    private final ControleAcces acces;

    public TableauDeBordService(OffreRepository offres, CandidatureRepository candidatures,
                                UtilisateurRepository utilisateurs, ControleAcces acces) {
        this.offres = offres;
        this.candidatures = candidatures;
        this.utilisateurs = utilisateurs;
        this.acces = acces;
    }

    public TableauDeBord calculer(Utilisateur responsable) {
        acces.exigerRole(responsable, Role.RESPONSABLE);
        Filiere filiere = responsable.getFiliere();

        Map<StatutOffre, Long> offresParStatut = new EnumMap<>(StatutOffre.class);
        long totalOffres = 0;
        for (StatutOffre statut : StatutOffre.values()) {
            long n = offres.countByFiliereAndStatut(filiere, statut);
            offresParStatut.put(statut, n);
            totalOffres += n;
        }

        Map<StatutCandidature, Long> candidaturesParStatut = new EnumMap<>(StatutCandidature.class);
        for (StatutCandidature statut : StatutCandidature.values()) {
            candidaturesParStatut.put(statut, candidatures.countByOffreFiliereAndStatut(filiere, statut));
        }
        long totalCandidatures = candidatures.countByOffreFiliere(filiere);

        long nombreEtudiants = utilisateurs.countByRoleAndFiliere(Role.ETUDIANT, filiere);
        long places = candidatures.compterEtudiantsPlaces(filiere);
        return new TableauDeBord(offresParStatut, totalOffres, candidaturesParStatut, totalCandidatures,
                nombreEtudiants, places);
    }
}
