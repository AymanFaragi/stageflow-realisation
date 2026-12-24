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

/** Tableau de bord du responsable de filière (EF-10). */
@Service
@Transactional(readOnly = true)
public class TableauDeBordService {

    private final OffreRepository offreRepository;
    private final CandidatureRepository candidatureRepository;
    private final UtilisateurRepository utilisateurRepository;

    public TableauDeBordService(OffreRepository offreRepository, CandidatureRepository candidatureRepository,
                                UtilisateurRepository utilisateurRepository) {
        this.offreRepository = offreRepository;
        this.candidatureRepository = candidatureRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public TableauDeBord calculer(Utilisateur responsable) {
        Autorisations.exigerRole(responsable, Role.RESPONSABLE);
        Filiere filiere = responsable.getFiliere();

        Map<StatutOffre, Long> offres = new EnumMap<>(StatutOffre.class);
        long totalOffres = 0;
        for (StatutOffre statut : StatutOffre.values()) {
            long nombre = offreRepository.countByFiliereAndStatut(filiere, statut);
            offres.put(statut, nombre);
            totalOffres += nombre;
        }

        Map<StatutCandidature, Long> candidatures = new EnumMap<>(StatutCandidature.class);
        for (StatutCandidature statut : StatutCandidature.values()) {
            candidatures.put(statut, candidatureRepository.countByOffreFiliereAndStatut(filiere, statut));
        }
        long totalCandidatures = candidatureRepository.countByOffreFiliere(filiere);

        long etudiants = utilisateurRepository.countByRoleAndFiliere(Role.ETUDIANT, filiere);
        long places = candidatureRepository.compterEtudiantsPlaces(filiere);

        return new TableauDeBord(filiere, offres, totalOffres, candidatures, totalCandidatures,
                etudiants, places, taux(places, etudiants));
    }

    static double taux(long places, long etudiants) {
        if (etudiants == 0) {
            return 0.0;
        }
        return 100.0 * places / etudiants;
    }
}
