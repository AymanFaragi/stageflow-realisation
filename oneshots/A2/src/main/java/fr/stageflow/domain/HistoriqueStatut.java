package fr.stageflow.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Trace d'un changement de statut (RG-02) : qui, quand, ancien et nouveau statut.
 * L'ancien statut est vide pour la création de l'entité.
 */
@Entity
@Table(name = "historique_statut",
        indexes = @Index(name = "idx_historique_entite", columnList = "type_entite, entite_id"))
public class HistoriqueStatut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_entite", nullable = false, length = 20)
    private TypeEntite typeEntite;

    @Column(name = "entite_id", nullable = false)
    private Long entiteId;

    @Column(name = "ancien_statut", length = 20)
    private String ancienStatut;

    @Column(name = "nouveau_statut", nullable = false, length = 20)
    private String nouveauStatut;

    @ManyToOne(optional = false)
    private Utilisateur auteur;

    @Column(name = "date_changement", nullable = false)
    private Instant dateChangement;

    @Column(length = 1000)
    private String commentaire;

    protected HistoriqueStatut() {
        // requis par JPA
    }

    public HistoriqueStatut(TypeEntite typeEntite, Long entiteId, String ancienStatut, String nouveauStatut,
                            Utilisateur auteur, Instant dateChangement, String commentaire) {
        this.typeEntite = typeEntite;
        this.entiteId = entiteId;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.auteur = auteur;
        this.dateChangement = dateChangement;
        this.commentaire = commentaire;
    }

    public Long getId() {
        return id;
    }

    public TypeEntite getTypeEntite() {
        return typeEntite;
    }

    public Long getEntiteId() {
        return entiteId;
    }

    public String getAncienStatut() {
        return ancienStatut;
    }

    public String getNouveauStatut() {
        return nouveauStatut;
    }

    /**
     * Libellé lisible de l'ancien statut (vide pour une création).
     */
    public String getAncienLibelle() {
        return libelle(ancienStatut);
    }

    public String getNouveauLibelle() {
        return libelle(nouveauStatut);
    }

    private String libelle(String code) {
        if (code == null) {
            return "—";
        }
        return typeEntite == TypeEntite.OFFRE
                ? StatutOffre.valueOf(code).getLibelle()
                : StatutCandidature.valueOf(code).getLibelle();
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public Instant getDateChangement() {
        return dateChangement;
    }

    public String getCommentaire() {
        return commentaire;
    }
}
