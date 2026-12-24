package fr.stageflow.service;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.TypeEntite;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.HistoriqueStatutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * Historisation des changements de statut (RG-02).
 */
@Service
@Transactional
public class HistoriqueService {

    private final HistoriqueStatutRepository repository;
    private final Clock horloge;

    public HistoriqueService(HistoriqueStatutRepository repository, Clock horloge) {
        this.repository = repository;
        this.horloge = horloge;
    }

    public void tracerOffre(Offre offre, StatutOffre ancien, Utilisateur auteur, String commentaire) {
        repository.save(new HistoriqueStatut(TypeEntite.OFFRE, offre.getId(),
                ancien == null ? null : ancien.name(), offre.getStatut().name(),
                auteur, Instant.now(horloge), commentaire));
    }

    public void tracerCandidature(Candidature candidature, StatutCandidature ancien, Utilisateur auteur,
                                  String commentaire) {
        repository.save(new HistoriqueStatut(TypeEntite.CANDIDATURE, candidature.getId(),
                ancien == null ? null : ancien.name(), candidature.getStatut().name(),
                auteur, Instant.now(horloge), commentaire));
    }

    @Transactional(readOnly = true)
    public List<HistoriqueStatut> historique(TypeEntite type, Long entiteId) {
        return repository.findByTypeEntiteAndEntiteIdOrderByDateChangementAscIdAsc(type, entiteId);
    }
}
