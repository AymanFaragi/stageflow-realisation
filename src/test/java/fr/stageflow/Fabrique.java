package fr.stageflow;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Construction d'objets métier pour les tests unitaires (identifiants affectés comme le ferait JPA).
 */
public final class Fabrique {

    public static final Instant MAINTENANT = Instant.parse("2026-03-01T10:00:00Z");
    private static final String EMPREINTE = "{noop}inutilise";
    private static final AtomicLong SEQUENCE = new AtomicLong(1000);

    private Fabrique() {
    }

    public static <T> T avecId(T entite) {
        ReflectionTestUtils.setField(entite, "id", SEQUENCE.incrementAndGet());
        return entite;
    }

    public static Filiere filiere(String code) {
        return avecId(new Filiere(code, "Filière " + code));
    }

    public static Entreprise entreprise(String nom) {
        return avecId(new Entreprise(nom));
    }

    public static Utilisateur etudiant(Filiere filiere) {
        return avecId(Utilisateur.etudiant("etu" + SEQUENCE.get(), EMPREINTE, "Prénom", "Étudiant", filiere));
    }

    public static Utilisateur responsable(Filiere filiere) {
        return avecId(Utilisateur.responsable("resp" + SEQUENCE.get(), EMPREINTE, "Prénom", "Responsable", filiere));
    }

    public static Utilisateur tuteur(Entreprise entreprise) {
        return avecId(Utilisateur.tuteur("tut" + SEQUENCE.get(), EMPREINTE, "Prénom", "Tuteur", entreprise));
    }

    /** Offre en brouillon d'un tuteur, ciblant une filière. */
    public static Offre offre(Utilisateur tuteur, Filiere filiere, int postes) {
        Offre offre = avecId(new Offre(tuteur, MAINTENANT));
        offre.modifier("Stage", "Description", filiere, 10, "Lyon", postes);
        return offre;
    }

    public static Offre offrePubliee(Utilisateur tuteur, Filiere filiere, int postes) {
        Offre offre = offre(tuteur, filiere, postes);
        offre.soumettre();
        offre.changerStatut(StatutOffre.PUBLIEE);
        return offre;
    }

    public static Candidature candidature(Offre offre, Utilisateur etudiant, StatutCandidature statut) {
        Candidature c = avecId(new Candidature(offre, etudiant, "Lettre", MAINTENANT));
        ReflectionTestUtils.setField(c, "statut", statut);
        return c;
    }
}
