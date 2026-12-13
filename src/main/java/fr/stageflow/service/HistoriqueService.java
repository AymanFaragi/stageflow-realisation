package fr.stageflow.service;

import fr.stageflow.domain.HistoriqueStatut;
import fr.stageflow.domain.TypeObjet;
import fr.stageflow.domain.Utilisateur;
import fr.stageflow.repository.HistoriqueStatutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Historisation des changements de statut (RG-02). */
@Service
@Transactional
public class HistoriqueService {

    private final HistoriqueStatutRepository repository;
    private final Clock horloge;

    public HistoriqueService(HistoriqueStatutRepository repository, Clock horloge) {
        this.repository = repository;
        this.horloge = horloge;
    }

    public void enregistrer(TypeObjet type, Long objetId, Enum<?> ancien, Enum<?> nouveau,
                            Utilisateur auteur, String commentaire) {
        repository.save(new HistoriqueStatut(type, objetId, ancien, nouveau, auteur,
                LocalDateTime.now(horloge), commentaire));
    }

    @Transactional(readOnly = true)
    public List<HistoriqueStatut> lister(TypeObjet type, Long objetId) {
        return repository.findByTypeObjetAndObjetIdOrderByDateChangementAscIdAsc(type, objetId);
    }
}
