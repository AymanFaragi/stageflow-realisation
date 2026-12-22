package fr.stageflow;

import fr.stageflow.domain.Candidature;
import fr.stageflow.domain.Entreprise;
import fr.stageflow.domain.Filiere;
import fr.stageflow.domain.Offre;
import fr.stageflow.domain.StatutCandidature;
import fr.stageflow.domain.Utilisateur;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Construction d'objets métier pour les tests unitaires (identifiants affectés comme le ferait JPA).
 */
public final class Fabrique {

    public static final Instant MAINTENANT = Instant.parse("2026-03-01T10:00:00Z");
    /** Jour de {@link #MAINTENANT} (horloge UTC des tests unitaires). */
    public static final LocalDate AUJOURDHUI = LocalDate.parse("2026-03-01");
    /** Date limite par défaut des offres fabriquées : dans 30 jours. */
    public static final LocalDate DATE_LIMITE = AUJOURDHUI.plusDays(30);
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

    /** Offre en brouillon d'un tuteur, ciblant une filière, avec une date limite dans 30 jours. */
    public static Offre offre(Utilisateur tuteur, Filiere filiere, int postes) {
        Offre offre = avecId(new Offre(tuteur, MAINTENANT));
        offre.modifier("Stage", "Description", filiere, 10, "Lyon", postes, DATE_LIMITE);
        return offre;
    }

    public static Offre offrePubliee(Utilisateur tuteur, Filiere filiere, int postes) {
        Offre offre = offre(tuteur, filiere, postes);
        offre.soumettre(AUJOURDHUI);
        offre.publier(AUJOURDHUI);
        return offre;
    }

    /** Offre publiée dont la date limite de candidature était hier. */
    public static Offre offreExpiree(Utilisateur tuteur, Filiere filiere, int postes) {
        Offre offre = offrePubliee(tuteur, filiere, postes);
        ReflectionTestUtils.setField(offre, "dateLimite", AUJOURDHUI.minusDays(1));
        return offre;
    }

    public static Candidature candidature(Offre offre, Utilisateur etudiant, StatutCandidature statut) {
        Candidature c = avecId(new Candidature(offre, etudiant, "Lettre", MAINTENANT));
        ReflectionTestUtils.setField(c, "statut", statut);
        return c;
    }
}
