package fr.stageflow;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

/** Fabrique d'objets du domaine pour les tests unitaires (identifiants attribués à la main). */
public final class Fabrique {

    public static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 3, 2, 10, 0);
    private static final String EMPREINTE = "{noop}inutile";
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
        return avecId(Utilisateur.etudiant("etu" + SEQUENCE.get(), EMPREINTE, "Eva", "Test", filiere));
    }

    public static Utilisateur responsable(Filiere filiere) {
        return avecId(Utilisateur.responsable("resp" + SEQUENCE.get(), EMPREINTE, "Rita", "Test", filiere));
    }

    public static Utilisateur tuteur(Entreprise entreprise) {
        return avecId(Utilisateur.tuteur("tut" + SEQUENCE.get(), EMPREINTE, "Tom", "Test", entreprise));
    }

    /** Offre en brouillon. */
    public static Offre offre(Utilisateur tuteur, Filiere filiere, int postes) {
        Offre offre = avecId(new Offre(tuteur, MAINTENANT));
        offre.definirContenu("Titre", "Description", filiere, 10, "Lyon", postes);
        return offre;
    }

    public static Offre offrePubliee(Utilisateur tuteur, Filiere filiere, int postes) {
        Offre offre = offre(tuteur, filiere, postes);
        offre.passerA(StatutOffre.SOUMISE);
        offre.passerA(StatutOffre.PUBLIEE);
        return offre;
    }

    public static Candidature candidature(Offre offre, Utilisateur etudiant) {
        return avecId(new Candidature(offre, etudiant, "Ma lettre", MAINTENANT));
    }
}
