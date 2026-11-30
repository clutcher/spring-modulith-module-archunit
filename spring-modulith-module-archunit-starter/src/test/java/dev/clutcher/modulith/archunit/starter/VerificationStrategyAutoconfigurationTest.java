package dev.clutcher.modulith.archunit.starter;

import dev.clutcher.modulith.archunit.rules.app.api.ApiForArchRuleCreation;
import dev.clutcher.modulith.archunit.rules.app.api.ApiForCustomizingArchRuleCreation;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

class VerificationStrategyAutoconfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(VerificationStrategyAutoconfiguration.class))
            .withUserConfiguration(LayeredArchitectureConfiguration.class);

    @Test
    void shouldKeepHexagonalRulesWhenCustomArchitectureRulesAreDeclared() {
        // given
        Map<String, ApiForArchRuleCreation> architectureProfilesByBeanNameMap = new HashMap<>();

        // when
        contextRunner.run(context -> architectureProfilesByBeanNameMap.putAll(context.getBeansOfType(ApiForArchRuleCreation.class)));

        // then
        Assertions.assertThat(architectureProfilesByBeanNameMap)
                .containsOnlyKeys("hexagonalArchRuleCreationService", "layeredArchRuleCreation");
    }

    @Test
    void shouldDropHexagonalRulesWhenDisabled() {
        // given
        String hexagonalRulesDisabled = "dev.clutcher.modulith.archunit.rules.hexagonal.enabled=false";
        Map<String, ApiForArchRuleCreation> architectureProfilesByBeanNameMap = new HashMap<>();

        // when
        contextRunner
                .withPropertyValues(hexagonalRulesDisabled)
                .run(context -> architectureProfilesByBeanNameMap.putAll(context.getBeansOfType(ApiForArchRuleCreation.class)));

        // then
        Assertions.assertThat(architectureProfilesByBeanNameMap).containsOnlyKeys("layeredArchRuleCreation");
    }

    @Configuration
    static class LayeredArchitectureConfiguration {

        @Bean("layeredArchRuleCreation")
        ApiForArchRuleCreation createLayeredArchRuleCreation() {
            return ApiForCustomizingArchRuleCreation
                    .forApplicabilityChecker((module, allClassesRelatedToModule) -> false)
                    .create();
        }
    }

}
