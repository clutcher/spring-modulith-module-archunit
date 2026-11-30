package dev.clutcher.modulith.archunit.rules.app.domain.services.library;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaParameter;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import dev.clutcher.modulith.archunit.rules.app.domain.model.RuleGroup;
import dev.clutcher.modulith.archunit.rules.app.domain.services.NamedArchRule;

import java.util.List;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

public class CodeConventionsRulesLibrary {

    public static List<NamedArchRule> allRules() {
        return List.of(
                new NamedArchRule("no-dto-in-class-names", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForNoDtoInClassNames(base)),
                new NamedArchRule("no-data-postfix-in-domain-class-names", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForNoDataPostfixInDomainClassNames(base + s.getDomainPackageMatcher())),
                new NamedArchRule("no-impl-postfix", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForNoImplPostfix(base, s.getGeneratedClassAnnotations())),
                new NamedArchRule("logger-field-naming", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForLoggerFieldNaming(base)),
                new NamedArchRule("spring-adapter-naming", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForSpringAdapterNaming(base + s.getSpringDrivingAdapterPackageMatcher())),
                new NamedArchRule("spring-adapter-public-parameter-types", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForSpringAdapterPublicParameterTypes(base + s.getSpringDrivingAdapterPackageMatcher())),
                new NamedArchRule("mapper-annotated-with-generated", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForMapperAnnotatedWithGenerated(base)),
                new NamedArchRule("api-method-parameter-type-naming", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForApiMethodParameterTypeNaming(base + s.getDrivingPortPackageMatcher()))
        );
    }

    public static ArchRule ruleForNoDtoInClassNames(String moduleBasePackage) {
        return classes()
                .that().resideInAPackage(moduleBasePackage + "..")
                .should(notHaveDtoInClassName())
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForNoDataPostfixInDomainClassNames(String domainPackage) {
        return noClasses()
                .that().resideInAPackage(domainPackage)
                .should().haveSimpleNameEndingWith("Data")
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForNoImplPostfix(String moduleBasePackage, String[] generatedClassAnnotations) {
        return noClasses()
                .that().resideInAPackage(moduleBasePackage + "..")
                .and(ArchRulePredicates.areNotAnnotatedWithAnyOf(generatedClassAnnotations))
                .should().haveSimpleNameEndingWith("Impl")
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForLoggerFieldNaming(String moduleBasePackage) {
        return fields()
                .that().areDeclaredInClassesThat().resideInAPackage(moduleBasePackage + "..")
                .and().haveRawType("org.slf4j.Logger")
                .should().haveName("LOGGER")
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForSpringAdapterNaming(String springAdapterPackage) {
        return classes()
                .that().resideInAPackage(springAdapterPackage)
                .should().haveSimpleNameEndingWith("Adapter")
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForSpringAdapterPublicParameterTypes(String springAdapterPackage) {
        return classes()
                .that().resideInAPackage(springAdapterPackage)
                .should(havePublicMethodParameterTypesStartingWithPublic())
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForMapperAnnotatedWithGenerated(String moduleBasePackage) {
        return classes()
                .that().resideInAPackage(moduleBasePackage + "..")
                .and().areAnnotatedWith("org.mapstruct.Mapper")
                .should(haveAnnotateWithGeneratedAnnotation())
                .allowEmptyShould(true);
    }

    public static ArchRule ruleForApiMethodParameterTypeNaming(String drivingPortPackage) {
        return classes()
                .that().resideInAPackage(drivingPortPackage)
                .should(haveMethodParameterTypesFollowingNamingConvention())
                .allowEmptyShould(true);
    }

    private static ArchCondition<JavaClass> notHaveDtoInClassName() {
        return new ArchCondition<>("not have 'dto' in class name, case-insensitive") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                if (javaClass.getSimpleName().toLowerCase().contains("dto")) {
                    events.add(SimpleConditionEvent.violated(javaClass,
                            String.format("Class <%s> contains 'dto' (case-insensitive) in its name",
                                    javaClass.getName())));
                }
            }
        };
    }

    private static ArchCondition<JavaClass> havePublicMethodParameterTypesStartingWithPublic() {
        return new ArchCondition<>("have public method parameter types starting with 'Public'") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                for (JavaMethod method : javaClass.getMethods()) {
                    if (!method.getOwner().equals(javaClass)) {
                        continue;
                    }
                    if (!method.getModifiers().contains(com.tngtech.archunit.core.domain.JavaModifier.PUBLIC)) {
                        continue;
                    }
                    for (JavaParameter parameter : method.getParameters()) {
                        JavaClass paramType = parameter.getRawType();
                        if (paramType.getPackageName().startsWith("java.")) {
                            continue;
                        }
                        if (!paramType.getSimpleName().startsWith("Public")) {
                            events.add(SimpleConditionEvent.violated(
                                    javaClass,
                                    String.format("Method <%s> in class <%s> has parameter type <%s> that does not start with 'Public'",
                                            method.getName(), javaClass.getName(), paramType.getSimpleName())
                            ));
                        }
                    }
                }
            }
        };
    }

    private static ArchCondition<JavaClass> haveAnnotateWithGeneratedAnnotation() {
        return new ArchCondition<>("have @AnnotateWith(Generated.class) annotation") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean hasAnnotateWithGenerated = javaClass.getAnnotations().stream()
                        .anyMatch(annotation -> annotation.getRawType().getName().equals("org.mapstruct.AnnotateWith"));
                if (!hasAnnotateWithGenerated) {
                    events.add(SimpleConditionEvent.violated(
                            javaClass,
                            String.format("Class <%s> is annotated with @Mapper but missing @AnnotateWith annotation",
                                    javaClass.getName())
                    ));
                }
            }
        };
    }

    private static ArchCondition<JavaClass> haveMethodParameterTypesFollowingNamingConvention() {
        return new ArchCondition<>("have method parameter types following naming conventions") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                for (JavaMethod method : javaClass.getMethods()) {
                    if (!method.getOwner().equals(javaClass)) {
                        continue;
                    }
                    String methodName = method.getName().toLowerCase();
                    List<JavaParameter> nonJavaParameters = method.getParameters().stream()
                            .filter(p -> !p.getRawType().getPackageName().startsWith("java."))
                            .toList();
                    for (JavaParameter parameter : nonJavaParameters) {
                        String paramTypeName = parameter.getRawType().getSimpleName();
                        checkParameterTypeConvention(javaClass, method, paramTypeName, methodName, events);
                    }
                }
            }

            private void checkParameterTypeConvention(JavaClass javaClass, JavaMethod method,
                                                      String paramTypeName, String methodName,
                                                      ConditionEvents events) {
                if ((methodName.contains("search") || methodName.contains("find")) && !paramTypeName.endsWith("Criteria")) {
                    addViolation(events, javaClass, method, paramTypeName, "Criteria");
                } else if (methodName.contains("create") && !paramTypeName.endsWith("Attributes")) {
                    addViolation(events, javaClass, method, paramTypeName, "Attributes");
                } else if ((methodName.contains("remove") || methodName.contains("delete")) && !paramTypeName.endsWith("Parameters")) {
                    addViolation(events, javaClass, method, paramTypeName, "Parameters");
                }
            }

            private void addViolation(ConditionEvents events, JavaClass javaClass, JavaMethod method,
                                      String paramTypeName, String expectedSuffix) {
                events.add(SimpleConditionEvent.violated(
                        javaClass,
                        String.format("Method <%s> in class <%s> has parameter type <%s> that does not end with '%s'",
                                method.getName(), javaClass.getName(), paramTypeName, expectedSuffix)
                ));
            }
        };
    }
}
