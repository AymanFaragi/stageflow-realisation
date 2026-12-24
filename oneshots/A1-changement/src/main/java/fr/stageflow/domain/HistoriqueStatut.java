package fr.stageflow.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Trace d'un changement de statut (RG-02) : qui, quand, ancien et nouveau statut.
 * L'ancien statut est vide pour l'entrée de création.
 */
@Entity
@Table(name = "historique_statut",
        indexes = @Index(name = "idx_historique_objet", columnList = "type_objet, objet_id"))
public class HistoriqueStatut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_objet", nullable = false, length = 20)
    private TypeObjet typeObjet;

    @Column(name = "objet_id", nullable = false)
    private Long objetId;

    @Column(name = "ancien_statut", length = 20)
    private String ancienStatut;

    @Column(name = "nouveau_statut", nullable = false, length = 20)
    private String nouveauStatut;

    @ManyToOne(optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @Column(name = "date_changement", nullable = false)
    private LocalDateTime dateChangement;

    @Column(length = 1000)
    private String commentaire;

    protected HistoriqueStatut() {
        // requis par JPA
    }

    public HistoriqueStatut(TypeObjet typeObjet, Long objetId, Enum<?> ancien, Enum<?> nouveau,
                            Utilisateur auteur, LocalDateTime date, String commentaire) {
        this.typeObjet = Objects.requireNonNull(typeObjet);
        this.objetId = Objects.requireNonNull(objetId);
        this.ancienStatut = ancien == null ? null : ancien.name();
        this.nouveauStatut = Objects.requireNonNull(nouveau).name();
        this.auteur = Objects.requireNonNull(auteur);
        this.dateChangement = Objects.requireNonNull(date);
        this.commentaire = commentaire;
    }

    public String getLibelleAncienStatut() {
        return ancienStatut == null ? "—" : libelle(ancienStatut);
    }

    public String getLibelleNouveauStatut() {
        return libelle(nouveauStatut);
    }

    private String libelle(String code) {
        return typeObjet == TypeObjet.OFFRE
                ? StatutOffre.valueOf(code).getLibelle()
                : StatutCandidature.valueOf(code).getLibelle();
    }

    public Long getId() {
        return id;
    }

    public TypeObjet getTypeObjet() {
        return typeObjet;
    }

    public Long getObjetId() {
        return objetId;
    }

    public String getAncienStatut() {
        return ancienStatut;
    }

    public String getNouveauStatut() {
        return nouveauStatut;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public LocalDateTime getDateChangement() {
        return dateChangement;
    }

    public String getCommentaire() {
        return commentaire;
    }
}
