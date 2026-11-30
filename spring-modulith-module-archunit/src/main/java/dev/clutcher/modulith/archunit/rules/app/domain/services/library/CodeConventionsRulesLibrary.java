package dev.clutcher.modulith.archunit.rules.app.domain.services.library;

import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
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
                new NamedArchRule("no-impl-postfix", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForNoImplPostfix(base, s.getGeneratedClassAnnotations())),
                new NamedArchRule("logger-field-naming", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForLoggerFieldNaming(base)),
                new NamedArchRule("mapper-annotated-with-generated", RuleGroup.CODE_CONVENTIONS,
                        (base, s) -> ruleForMapperAnnotatedWithGenerated(base))
        );
    }

    public static ArchRule ruleForNoDtoInClassNames(String moduleBasePackage) {
        return classes()
                .that().resideInAPackage(moduleBasePackage + "..")
                .should(notHaveDtoInClassName())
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

    public static ArchRule ruleForMapperAnnotatedWithGenerated(String moduleBasePackage) {
        return classes()
                .that().resideInAPackage(moduleBasePackage + "..")
                .and().areAnnotatedWith("org.mapstruct.Mapper")
                .should(haveAnnotateWithGeneratedAnnotation())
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

    private static ArchCondition<JavaClass> haveAnnotateWithGeneratedAnnotation() {
        return new ArchCondition<>("have @AnnotateWith(Generated.class) annotation") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean hasAnnotateWithGenerated = javaClass.getAnnotations().stream()
                        .anyMatch(CodeConventionsRulesLibrary::isAnnotateWithGenerated);
                if (!hasAnnotateWithGenerated) {
                    events.add(SimpleConditionEvent.violated(
                            javaClass,
                            String.format("Class <%s> is annotated with @Mapper but missing @AnnotateWith(Generated.class) annotation",
                                    javaClass.getName())
                    ));
                }
            }
        };
    }

    private static boolean isAnnotateWithGenerated(JavaAnnotation<JavaClass> annotation) {
        if (!annotation.getRawType().getName().equals("org.mapstruct.AnnotateWith")) {
            return false;
        }

        Object annotationType = annotation.getProperties().get("value");
        if (!(annotationType instanceof JavaClass annotationClass)) {
            return false;
        }

        return annotationClass.getSimpleName().equals("Generated");
    }

}
