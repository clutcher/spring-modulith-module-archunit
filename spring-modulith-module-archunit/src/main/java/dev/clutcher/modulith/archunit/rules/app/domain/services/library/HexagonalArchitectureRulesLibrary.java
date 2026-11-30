package dev.clutcher.modulith.archunit.rules.app.domain.services.library;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.Architectures;
import dev.clutcher.modulith.archunit.rules.app.domain.model.RuleGroup;
import dev.clutcher.modulith.archunit.rules.app.spi.HexagonalArchitectureSettings;
import dev.clutcher.modulith.archunit.rules.app.domain.services.NamedArchRule;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

public class HexagonalArchitectureRulesLibrary {

    public static List<NamedArchRule> allRules() {
        return List.of(
                new NamedArchRule("layer-definition", RuleGroup.LAYER,
                        HexagonalArchitectureRulesLibrary::createLayerDefinitionRule),
                new NamedArchRule("domain-model-dependency-restriction", RuleGroup.LAYER,
                        HexagonalArchitectureRulesLibrary::ruleForDomainModelDependencyRestriction),
                new NamedArchRule("module-root-package-structure", RuleGroup.PACKAGE_STRUCTURE,
                        HexagonalArchitectureRulesLibrary::ruleForModuleRootPackageStructure),
                new NamedArchRule("application-ports-package-structure", RuleGroup.PACKAGE_STRUCTURE,
                        HexagonalArchitectureRulesLibrary::ruleForApplicationPortsPackageStructure),
                new NamedArchRule("adapters-package-structure", RuleGroup.PACKAGE_STRUCTURE,
                        HexagonalArchitectureRulesLibrary::ruleForAdaptersPackageStructure),
                new NamedArchRule("application-services", RuleGroup.DEV_STANDARDS,
                        HexagonalArchitectureRulesLibrary::ruleForApplicationServices),
                new NamedArchRule("driving-ports", RuleGroup.DEV_STANDARDS,
                        HexagonalArchitectureRulesLibrary::ruleForDrivingPorts),
                new NamedArchRule("driven-ports", RuleGroup.DEV_STANDARDS,
                        HexagonalArchitectureRulesLibrary::ruleForDrivenPorts),
                new NamedArchRule("driven-adapters", RuleGroup.DEV_STANDARDS,
                        HexagonalArchitectureRulesLibrary::ruleForDrivenAdapters),
                new NamedArchRule("domain-model-not-exposed-in-controllers", RuleGroup.DEV_STANDARDS,
                        HexagonalArchitectureRulesLibrary::ruleForDomainModelNotExposedInControllers),
                new NamedArchRule("domain-model-only-records-or-pojos", RuleGroup.DEV_STANDARDS,
                        HexagonalArchitectureRulesLibrary::ruleForDomainModelOnlyRecordsOrPojos)
        );
    }

    private static final String HEXAGONAL_DRIVING_PORTS_LAYER_NAME = "Driving Ports";
    private static final String HEXAGONAL_DRIVEN_PORTS_LAYER_NAME = "Driven Ports";
    private static final String HEXAGONAL_DRIVING_ADAPTERS_LAYER_NAME = "Driving Adapters";
    private static final String HEXAGONAL_DRIVEN_ADAPTERS_LAYER_NAME = "Driven Adapters";
    private static final String HEXAGONAL_APPLICATION_SERVICES_LAYER_NAME = "Application Services";
    private static final String HEXAGONAL_APPLICATION_CONFIGURATION_LAYER_NAME = "Application Configuration";

    public static Architectures.LayeredArchitecture createLayerDefinitionRule(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return Architectures.layeredArchitecture()
                .consideringAllDependencies()
                .withOptionalLayers(true)

                .layer(HEXAGONAL_DRIVING_PORTS_LAYER_NAME).definedBy(moduleBasePackage + properties.getDrivingPortPackageMatcher())
                .layer(HEXAGONAL_DRIVEN_PORTS_LAYER_NAME).definedBy(moduleBasePackage + properties.getDrivenPortPackageMatcher())
                .layer(HEXAGONAL_DRIVING_ADAPTERS_LAYER_NAME).definedBy(moduleBasePackage + properties.getDrivingAdapterPackageMatcher())
                .layer(HEXAGONAL_DRIVEN_ADAPTERS_LAYER_NAME).definedBy(moduleBasePackage + properties.getDrivenAdapterPackageMatcher())
                .layer(HEXAGONAL_APPLICATION_SERVICES_LAYER_NAME).definedBy(moduleBasePackage + properties.getApplicationServicesPackageMatcher())
                .layer(HEXAGONAL_APPLICATION_CONFIGURATION_LAYER_NAME).definedBy(moduleBasePackage + properties.getApplicationConfigurationPackageMatcher())

                .whereLayer(HEXAGONAL_DRIVING_PORTS_LAYER_NAME)
                .mayOnlyBeAccessedByLayers(
                        HEXAGONAL_DRIVING_ADAPTERS_LAYER_NAME,
                        HEXAGONAL_APPLICATION_SERVICES_LAYER_NAME,
                        HEXAGONAL_APPLICATION_CONFIGURATION_LAYER_NAME)
                .ignoreDependency(
                        resideOutsideOfPackage(moduleBasePackage + ".."),
                        resideInAPackage(moduleBasePackage + "..")
                )

                .whereLayer(HEXAGONAL_DRIVEN_PORTS_LAYER_NAME)
                .mayOnlyBeAccessedByLayers(
                        HEXAGONAL_DRIVEN_ADAPTERS_LAYER_NAME,
                        HEXAGONAL_APPLICATION_SERVICES_LAYER_NAME,
                        HEXAGONAL_APPLICATION_CONFIGURATION_LAYER_NAME)

                .whereLayer(HEXAGONAL_APPLICATION_SERVICES_LAYER_NAME)
                .mayOnlyBeAccessedByLayers(
                        HEXAGONAL_DRIVING_PORTS_LAYER_NAME,
                        HEXAGONAL_DRIVEN_PORTS_LAYER_NAME,
                        HEXAGONAL_APPLICATION_CONFIGURATION_LAYER_NAME)

                .whereLayer(HEXAGONAL_DRIVING_ADAPTERS_LAYER_NAME)
                .mayOnlyBeAccessedByLayers(HEXAGONAL_APPLICATION_CONFIGURATION_LAYER_NAME)

                .whereLayer(HEXAGONAL_DRIVEN_ADAPTERS_LAYER_NAME)
                .mayOnlyBeAccessedByLayers(HEXAGONAL_APPLICATION_CONFIGURATION_LAYER_NAME);
    }

    public static ArchRule ruleForModuleRootPackageStructure(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return noClasses()
                .that().resideInAPackage(moduleBasePackage + "..")
                .should().resideOutsideOfPackages(
                        moduleBasePackage + properties.getApplicationRoot() + "..",
                        moduleBasePackage + properties.getApplicationConfigurationPackageMatcher(),
                        moduleBasePackage + properties.getDrivingAdapterPackageMatcher(),
                        moduleBasePackage + properties.getDrivenAdapterPackageMatcher()
                )
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForApplicationPortsPackageStructure(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return noClasses()
                .that().resideInAPackage(moduleBasePackage + properties.getApplicationRoot() + "..")
                .should().resideOutsideOfPackages(
                        moduleBasePackage + properties.getDrivingPortPackageMatcher(),
                        moduleBasePackage + properties.getDrivenPortPackageMatcher(),
                        moduleBasePackage + properties.getApplicationServicesPackageMatcher(),
                        moduleBasePackage + properties.getDomainModelPackageMatcher()
                )
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForAdaptersPackageStructure(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return noClasses()
                .that().resideInAnyPackage(
                        moduleBasePackage + properties.getDrivingAdapterPackageMatcher(),
                        moduleBasePackage + properties.getDrivenAdapterPackageMatcher()
                )
                .should().resideInAPackage(
                        moduleBasePackage + properties.getApplicationRoot() + ".."
                )
                .allowEmptyShould(true);
    }


    public static ArchRule ruleForDrivingPorts(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return classes()
                .that().resideInAPackage(moduleBasePackage + properties.getDrivingPortPackageMatcher())
                .and().doNotHaveSimpleName("package-info")
                .should().beInterfaces()
                .andShould().haveSimpleNameStartingWith("ApiFor")
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForDrivenPorts(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return classes()
                .that().resideInAPackage(moduleBasePackage + properties.getDrivenPortPackageMatcher())
                .should().beInterfaces()
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForApplicationServices(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return classes()
                .that().resideInAPackage(moduleBasePackage + properties.getApplicationServicesPackageMatcher())
                .and().implement(resideInAPackage(moduleBasePackage + properties.getDrivingPortPackageMatcher()))
                .should().haveSimpleNameEndingWith("Service")
                .orShould().haveSimpleNameEndingWith("ServiceBuilder")
                .orShould().haveSimpleNameEndingWith("ServiceFactory")
                .andShould().notBeInterfaces()
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForDrivenAdapters(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return classes()
                .that()
                .resideInAPackage(moduleBasePackage + properties.getDrivenAdapterPackageMatcher())
                .and()
                .implement(resideInAPackage(moduleBasePackage + properties.getDrivenPortPackageMatcher()))
                .should()
                .haveSimpleNameContaining("Using")
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForDomainModelDependencyRestriction(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        // Domain model package is included in basePackages to allow domain classes to reference each other
        String[] basePackages = {
                moduleBasePackage + properties.getDomainModelPackageMatcher(),
                "java..",
                "lombok..",
                "org.springframework.stereotype.Component",
                "org.springframework.stereotype.Service",
                "org.slf4j.."
        };
        String[] additionalPackages = properties.getAdditionalDomainModelAllowedPackages();
        String[] allPackages = mergePackages(basePackages, additionalPackages);

        return classes()
                .that().resideInAPackage(moduleBasePackage + properties.getDomainModelPackageMatcher())
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(allPackages)
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForDomainModelNotExposedInControllers(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        String domainModelPackage = moduleBasePackage + properties.getDomainModelPackageMatcher();
        String[] controllerAnnotations = properties.getControllerAnnotations();

        var classesRule = classes().that().areAnnotatedWith(controllerAnnotations[0]);
        for (int i = 1; i < controllerAnnotations.length; i++) {
            classesRule = classesRule.or().areAnnotatedWith(controllerAnnotations[i]);
        }

        return classesRule
                .should(notReturnDomainModelTypes(domainModelPackage))
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForDomainModelOnlyRecordsOrPojos(String moduleBasePackage, HexagonalArchitectureSettings properties) {
        return classes()
                .that().resideInAPackage(moduleBasePackage + properties.getDomainModelPackageMatcher())
                .should(beRecordEnumOrPojo())
                .allowEmptyShould(true);
    }

    private static ArchCondition<JavaClass> beRecordEnumOrPojo() {
        return new ArchCondition<>("be a record, enum, or a POJO (concrete class with private fields and getters)") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                if (javaClass.isRecord() || javaClass.isEnum()) {
                    return;
                }
                if (javaClass.isAnonymousClass() || javaClass.getModifiers().contains(JavaModifier.SYNTHETIC)) {
                    return;
                }
                if (isException(javaClass)) {
                    return;
                }
                if (isSealed(javaClass)) {
                    return;
                }
                if (javaClass.isInterface()) {
                    events.add(SimpleConditionEvent.violated(javaClass,
                            String.format("Class <%s> is an interface, expected record, enum, or POJO", javaClass.getName())));
                    return;
                }
                if (javaClass.getModifiers().contains(JavaModifier.ABSTRACT)) {
                    events.add(SimpleConditionEvent.violated(javaClass,
                            String.format("Class <%s> is abstract, expected record, enum, or POJO", javaClass.getName())));
                    return;
                }
                if (javaClass.isAnnotation()) {
                    events.add(SimpleConditionEvent.violated(javaClass,
                            String.format("Class <%s> is an annotation, expected record, enum, or POJO", javaClass.getName())));
                    return;
                }
                List<JavaField> instanceFields = javaClass.getFields().stream()
                        .filter(field -> !field.getModifiers().contains(JavaModifier.STATIC))
                        .filter(field -> !field.getModifiers().contains(JavaModifier.SYNTHETIC))
                        .toList();
                if (instanceFields.isEmpty()) {
                    events.add(SimpleConditionEvent.violated(javaClass,
                            String.format("Class <%s> has no instance fields, not a valid POJO", javaClass.getName())));
                    return;
                }

                instanceFields.forEach(field -> checkPojoField(javaClass, field, events));
            }
        };
    }

    private static void checkPojoField(JavaClass javaClass, JavaField field, ConditionEvents events) {
        if (!field.getModifiers().contains(JavaModifier.PRIVATE)) {
            events.add(SimpleConditionEvent.violated(javaClass,
                    String.format("Field <%s> of class <%s> is not private, expected POJO with private fields and getters",
                            field.getName(), javaClass.getName())));
            return;
        }

        String capitalizedFieldName = capitalize(field.getName());
        if (!hasGetter(javaClass, capitalizedFieldName)) {
            events.add(SimpleConditionEvent.violated(javaClass,
                    String.format("Field <%s> of class <%s> has no getter get%s() or is%s(), expected POJO with private fields and getters",
                            field.getName(), javaClass.getName(), capitalizedFieldName, capitalizedFieldName)));
        }
    }

    private static boolean hasGetter(JavaClass javaClass, String capitalizedFieldName) {
        return javaClass.getMethods().stream()
                .filter(method -> method.getParameters().isEmpty())
                .map(JavaMethod::getName)
                .anyMatch(name -> name.equals("get" + capitalizedFieldName) || name.equals("is" + capitalizedFieldName));
    }

    private static String capitalize(String name) {
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static boolean isSealed(JavaClass javaClass) {
        try {
            return javaClass.reflect().isSealed();
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isException(JavaClass javaClass) {
        return javaClass.getAllRawSuperclasses().stream()
                .anyMatch(superclass -> superclass.getName().equals("java.lang.Exception")
                        || superclass.getName().equals("java.lang.RuntimeException"));
    }

    private static ArchCondition<JavaClass> notReturnDomainModelTypes(String domainModelPackage) {
        return new ArchCondition<>("not return domain model types from public methods") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                for (JavaMethod method : javaClass.getMethods()) {
                    if (!method.getModifiers().contains(com.tngtech.archunit.core.domain.JavaModifier.PUBLIC)) {
                        continue;
                    }
                    JavaClass returnType = method.getRawReturnType();
                    if (returnType.getPackageName().matches(convertToRegex(domainModelPackage))) {
                        events.add(SimpleConditionEvent.violated(
                                javaClass,
                                String.format("Method <%s> in class <%s> returns domain model type <%s>",
                                        method.getName(), javaClass.getName(), returnType.getName())
                        ));
                    }
                }
            }
        };
    }

    private static String convertToRegex(String packageMatcher) {
        return packageMatcher
                .replace(".", "\\.")
                .replace("\\.\\.", ".*");
    }

    private static String[] mergePackages(String[] base, String[] additional) {
        return Stream.concat(Arrays.stream(base), Arrays.stream(additional)).toArray(String[]::new);
    }
}
