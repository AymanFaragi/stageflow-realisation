package fr.stageflow;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackages;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** T-01.5 : règles de dépendance AR-01 à AR-09 d'architecture.md. */
@AnalyzeClasses(packages = "fr.stageflow", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String WEB = "fr.stageflow.web..";
    private static final String APPLICATION = "fr.stageflow.application..";
    private static final String DOMAINE = "fr.stageflow.domaine..";
    private static final String PERSISTANCE = "fr.stageflow.persistance..";
    private static final String DEMONSTRATION = "fr.stageflow.demonstration..";
    private static final String PROJET = "fr.stageflow..";

    @ArchTest
    static final ArchRule ar01WebSansPersistance = noClasses().that().resideInAPackage(WEB)
            .should().dependOnClassesThat().resideInAPackage(PERSISTANCE)
            .as("AR-01 : web ne dépend pas de persistance");

    @ArchTest
    static final ArchRule ar01WebSansEntite = noClasses().that().resideInAPackage(WEB)
            .should().dependOnClassesThat().areAnnotatedWith(Entity.class)
            .as("AR-01 : web ne dépend d'aucune entité");

    @ArchTest
    static final ArchRule ar02ApplicationSansHttp = noClasses().that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage(WEB, "jakarta.servlet..",
                    "org.springframework.web..", "org.springframework.http..")
            .as("AR-02 : application ne dépend ni de web ni de HTTP");

    @ArchTest
    static final ArchRule ar03DomaineIsole = noClasses().that().resideInAPackage(DOMAINE)
            .should().dependOnClassesThat(resideInAPackage("org.springframework..")
                    .or(resideInAPackage(PROJET).and(resideOutsideOfPackages(DOMAINE))))
            .as("AR-03 : domaine ne dépend ni de Spring ni d'un autre paquet");

    @ArchTest
    static final ArchRule ar04PersistanceVersDomaine = noClasses().that().resideInAPackage(PERSISTANCE)
            .should().dependOnClassesThat(resideInAPackage(PROJET)
                    .and(resideOutsideOfPackages(PERSISTANCE, DOMAINE)))
            .as("AR-04 : persistance ne dépend que de domaine");

    @ArchTest
    static final ArchRule ar05DemonstrationJamaisUtilisee = noClasses().that().resideOutsideOfPackage(DEMONSTRATION)
            .should().dependOnClassesThat().resideInAPackage(DEMONSTRATION)
            .as("AR-05 : aucun paquet ne dépend de demonstration");

    @ArchTest
    static final ArchRule ar05DemonstrationLimitee = noClasses().that().resideInAPackage(DEMONSTRATION)
            .should().dependOnClassesThat(resideInAPackage(PROJET)
                    .and(resideOutsideOfPackages(DEMONSTRATION, DOMAINE, PERSISTANCE)))
            .as("AR-05 : demonstration ne dépend que de domaine et persistance");

    @ArchTest
    static final ArchRule ar06SansCycle = slices().matching("fr.stageflow.(*)..").should().beFreeOfCycles()
            .as("AR-06 : aucun cycle entre les paquets");

    @ArchTest
    static final ArchRule ar07ServicesProteges = methods()
            .that().areDeclaredInClassesThat().areAnnotatedWith(Service.class)
            .and().arePublic().and().doNotHaveName("loadUserByUsername")
            .should().beAnnotatedWith(PreAuthorize.class)
            .as("AR-07 : toute méthode publique d'un service porte @PreAuthorize");

    @ArchTest
    static final ArchRule ar08TransactionsSurClasses = noClasses()
            .that().resideOutsideOfPackages(APPLICATION, DEMONSTRATION)
            .should().beAnnotatedWith(Transactional.class)
            .orShould().beAnnotatedWith(jakarta.transaction.Transactional.class)
            .as("AR-08 : pas de classe @Transactional hors application et demonstration");

    @ArchTest
    static final ArchRule ar08TransactionsSurMethodes = noMethods()
            .that().areDeclaredInClassesThat().resideOutsideOfPackages(APPLICATION, DEMONSTRATION)
            .should().beAnnotatedWith(Transactional.class)
            .orShould().beAnnotatedWith(jakarta.transaction.Transactional.class)
            .as("AR-08 : pas de méthode @Transactional hors application et demonstration");

    @ArchTest
    static final ArchRule ar09SansSetStatut = noMethods()
            .that().areDeclaredInClassesThat().resideInAPackage(DOMAINE)
            .should().haveName("setStatut")
            .as("AR-09 : aucune classe de domaine n'a de méthode setStatut");

    @ArchTest
    static final ArchRule paquetsConnus = classes()
            .should().resideInAnyPackage("fr.stageflow", WEB, APPLICATION, DOMAINE, PERSISTANCE, DEMONSTRATION)
            .as("Les seuls paquets sont ceux d'architecture.md § 1");
}
