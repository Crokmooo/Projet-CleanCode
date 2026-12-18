package fr.cleancode.backend;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@DisplayName("Architecture hexagonale")
class ArchitectureTest {

    private static final JavaClasses PRODUCTION_CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("fr.cleancode.backend");

    @Test
    @DisplayName("le domaine ne dépend que du JDK")
    void domainDependsOnlyOnJdk() {
        classes().that().resideInAPackage("..domain..")
                .should().onlyDependOnClassesThat().resideInAnyPackage("..domain..", "java..")
                .check(PRODUCTION_CLASSES);
    }

    @Test
    @DisplayName("l'application ne dépend que du domaine et du JDK, sans Spring")
    void applicationDependsOnlyOnDomain() {
        classes().that().resideInAPackage("..application..")
                .should().onlyDependOnClassesThat().resideInAnyPackage("..application..", "..domain..", "java..")
                .check(PRODUCTION_CLASSES);
    }

    @Test
    @DisplayName("seule l'infrastructure dépend des autres couches, jamais l'inverse")
    void layersRespectHexagonalDirection() {
        layeredArchitecture()
                .consideringOnlyDependenciesInLayers()
                .layer("Domaine").definedBy("..domain..")
                .layer("Application").definedBy("..application..")
                .layer("Infrastructure").definedBy("..infrastructure..")
                .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
                .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure")
                .whereLayer("Domaine").mayOnlyBeAccessedByLayers("Application", "Infrastructure")
                .check(PRODUCTION_CLASSES);
    }

    @Test
    @DisplayName("les paquets du domaine n'ont pas de dépendance circulaire")
    void domainPackagesAreFreeOfCycles() {
        slices().matching("fr.cleancode.backend.domain.(*)..")
                .should().beFreeOfCycles()
                .check(PRODUCTION_CLASSES);
    }
}
