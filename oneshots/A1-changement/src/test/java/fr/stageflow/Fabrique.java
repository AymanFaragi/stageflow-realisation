package fr.stageflow;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutOffre;
import fr.stageflow.domain.Utilisateur;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

/** Fabrique d'objets du domaine pour les tests unitaires (identifiants attribués à la main). */
public final class Fabrique {

    public static final LocalDateTime MAINTENANT = LocalDateTime.of(2026, 3, 2, 10, 0);
    /** Date limite de candidature par défaut des offres de test : un mois après {@link #MAINTENANT}. */
    public static final LocalDate DATE_LIMITE = MAINTENANT.toLocalDate().plusDays(30);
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

    /** Offre en brouillon, avec la date limite par défaut. */
    public static Offre offre(Utilisateur tuteur, Filiere filiere, int postes) {
        return offre(tuteur, filiere, postes, DATE_LIMITE);
    }

    /** Offre en brouillon avec une date limite donnée (éventuellement vide). */
    public static Offre offre(Utilisateur tuteur, Filiere filiere, int postes, LocalDate dateLimite) {
        Offre offre = avecId(new Offre(tuteur, MAINTENANT));
        offre.definirContenu("Titre", "Description", filiere, 10, "Lyon", postes, dateLimite);
        return offre;
    }

    public static Offre offrePubliee(Utilisateur tuteur, Filiere filiere, int postes) {
        return offrePubliee(tuteur, filiere, postes, DATE_LIMITE);
    }

    /** Offre publiée (les contrôles de date des services ne sont pas appliqués ici). */
    public static Offre offrePubliee(Utilisateur tuteur, Filiere filiere, int postes, LocalDate dateLimite) {
        Offre offre = offre(tuteur, filiere, postes, dateLimite);
        offre.passerA(StatutOffre.SOUMISE);
        offre.passerA(StatutOffre.PUBLIEE);
        return offre;
    }

    public static Candidature candidature(Offre offre, Utilisateur etudiant) {
        return avecId(new Candidature(offre, etudiant, "Ma lettre", MAINTENANT));
    }
}
