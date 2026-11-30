package dev.clutcher.modulith.archunit;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.EvaluationResult;
import dev.clutcher.modulith.archunit.rules.app.domain.services.library.CodeConventionsRulesLibrary;
import dev.clutcher.modulith.archunit.rules.app.domain.services.library.HexagonalArchitectureRulesLibrary;
import dev.clutcher.modulith.archunit.rules.out.spring.HexagonalPackageSettingsUsingSpringProperties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ClassNamingRulesTest {

    private static final String EXAMPLES_PACKAGE = "dev.clutcher.modulith.archunit.examples.hexagonal";
    private static final String CLASS_NAMING_MODULE = EXAMPLES_PACKAGE + ".valid.classNaming";
    private static final String DATA_IN_DOMAIN_CLASS_NAME_MODULE = EXAMPLES_PACKAGE + ".invalid.dataInClassName";

    private final HexagonalPackageSettingsUsingSpringProperties settings = new HexagonalPackageSettingsUsingSpringProperties();

    @Test
    void shouldAcceptClassNamesWhenTheyDoNotContainDto() {
        // given
        JavaClasses moduleClasses = importModule(CLASS_NAMING_MODULE);

        // when
        EvaluationResult result = CodeConventionsRulesLibrary
                .ruleForNoDtoInClassNames(CLASS_NAMING_MODULE)
                .evaluate(moduleClasses);

        // then
        Assertions.assertFalse(result.hasViolation(), result.getFailureReport().toString());
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
            "invalid.dtoInClassName,              app.domain.model.OrderDto",
            "invalid.uppercaseDtoInClassName,     app.domain.model.OrderDTO",
            "invalid.dtoInAdapterClassName,       in.rest.OrderResponse$EntryDto",
            "invalid.dtoInDrivenAdapterClassName, out.rest.ProductDto"
    })
    void shouldRejectClassWhenItsNameContainsDtoInAnyLetterCaseAndAnyPackage(String module, String className) {
        // given
        String modulePackage = EXAMPLES_PACKAGE + "." + module;
        JavaClasses moduleClasses = importModule(modulePackage);

        // when
        EvaluationResult result = CodeConventionsRulesLibrary
                .ruleForNoDtoInClassNames(modulePackage)
                .evaluate(moduleClasses);

        // then
        Assertions.assertTrue(result.getFailureReport().toString().contains(
                "Class <" + modulePackage + "." + className + "> contains 'dto' (case-insensitive) in its name"));
    }

    @Test
    void shouldAcceptDataInClassNamesWhenItIsNotADomainClassPostfix() {
        // given
        JavaClasses moduleClasses = importModule(CLASS_NAMING_MODULE);

        // when
        EvaluationResult result = HexagonalArchitectureRulesLibrary
                .ruleForNoDataPostfixInDomainClassNames(CLASS_NAMING_MODULE, settings)
                .evaluate(moduleClasses);

        // then
        Assertions.assertFalse(result.hasViolation(), result.getFailureReport().toString());
    }

    @Test
    void shouldRejectDomainClassWhenItsNameEndsWithData() {
        // given
        JavaClasses moduleClasses = importModule(DATA_IN_DOMAIN_CLASS_NAME_MODULE);

        // when
        EvaluationResult result = HexagonalArchitectureRulesLibrary
                .ruleForNoDataPostfixInDomainClassNames(DATA_IN_DOMAIN_CLASS_NAME_MODULE, settings)
                .evaluate(moduleClasses);

        // then
        Assertions.assertTrue(result.getFailureReport().toString().contains(
                "Class <" + DATA_IN_DOMAIN_CLASS_NAME_MODULE + ".app.domain.model.OrderData> has simple name ending with 'Data'"));
    }

    private static JavaClasses importModule(String modulePackage) {
        return new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.ONLY_INCLUDE_TESTS)
                .importPackages(modulePackage);
    }
}
