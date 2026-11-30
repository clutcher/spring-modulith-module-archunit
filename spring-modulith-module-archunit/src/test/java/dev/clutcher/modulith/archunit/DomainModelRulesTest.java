package dev.clutcher.modulith.archunit;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.EvaluationResult;
import dev.clutcher.modulith.archunit.rules.app.domain.services.library.HexagonalArchitectureRulesLibrary;
import dev.clutcher.modulith.archunit.rules.out.spring.HexagonalPackageSettingsUsingSpringProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DomainModelRulesTest {

    private static final String DOMAIN_MODEL_TYPES_MODULE =
            "dev.clutcher.modulith.archunit.examples.hexagonal.valid.domainModelTypes";
    private static final String CROSS_MODULE_DOMAIN_DEPENDENCY_MODULE =
            "dev.clutcher.modulith.archunit.examples.hexagonal.invalid.crossModuleDomainDependency";
    private static final String EXTERNAL_LIBRARY_DEPENDENCY_MODULE =
            "dev.clutcher.modulith.archunit.examples.hexagonal.invalid.domainModelDependencyViolation";

    private final HexagonalPackageSettingsUsingSpringProperties settings = new HexagonalPackageSettingsUsingSpringProperties();

    @Test
    void shouldAcceptDomainModelWhenItsClassesUseEachOther() {
        // given
        JavaClasses moduleClasses = importModule(DOMAIN_MODEL_TYPES_MODULE);

        // when
        EvaluationResult result = HexagonalArchitectureRulesLibrary
                .ruleForDomainModelDependencyRestriction(DOMAIN_MODEL_TYPES_MODULE, settings)
                .evaluate(moduleClasses);

        // then
        Assertions.assertFalse(result.hasViolation(), result.getFailureReport().toString());
    }

    @Test
    void shouldRejectDomainModelWhenItUsesTheDomainModelOfAnotherModule() {
        // given
        JavaClasses moduleClasses = importModule(CROSS_MODULE_DOMAIN_DEPENDENCY_MODULE);

        // when
        EvaluationResult result = HexagonalArchitectureRulesLibrary
                .ruleForDomainModelDependencyRestriction(CROSS_MODULE_DOMAIN_DEPENDENCY_MODULE, settings)
                .evaluate(moduleClasses);

        // then
        Assertions.assertTrue(result.getFailureReport().toString().contains(
                "has type <dev.clutcher.modulith.archunit.examples.hexagonal.valid.standard.app.domain.model.Order>"));
    }

    @Test
    void shouldRejectDomainModelWhenItUsesALibraryOutsideTheAllowedPackages() {
        // given
        JavaClasses moduleClasses = importModule(EXTERNAL_LIBRARY_DEPENDENCY_MODULE);

        // when
        EvaluationResult result = HexagonalArchitectureRulesLibrary
                .ruleForDomainModelDependencyRestriction(EXTERNAL_LIBRARY_DEPENDENCY_MODULE, settings)
                .evaluate(moduleClasses);

        // then
        Assertions.assertTrue(result.getFailureReport().toString().contains(
                "has type <org.springframework.context.ApplicationContext>"));
    }

    @Test
    void shouldAcceptRecordsEnumsExceptionsSealedInterfacesAndPojosWithGettersInDomainModel() {
        // given
        JavaClasses moduleClasses = importModule(DOMAIN_MODEL_TYPES_MODULE);

        // when
        EvaluationResult result = HexagonalArchitectureRulesLibrary
                .ruleForDomainModelOnlyRecordsOrPojos(DOMAIN_MODEL_TYPES_MODULE, settings)
                .evaluate(moduleClasses);

        // then
        Assertions.assertFalse(result.hasViolation(), result.getFailureReport().toString());
    }

    private static JavaClasses importModule(String modulePackage) {
        return new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.ONLY_INCLUDE_TESTS)
                .importPackages(modulePackage);
    }
}
