package dev.clutcher.modulith.archunit.rules.app.domain.services;

import com.tngtech.archunit.lang.ArchRule;
import dev.clutcher.modulith.archunit.rules.app.domain.model.RuleGroup;
import dev.clutcher.modulith.archunit.rules.app.spi.HexagonalArchitectureSettings;

import java.util.function.BiFunction;

public record NamedArchRule(String id, RuleGroup group,
                            BiFunction<String, HexagonalArchitectureSettings, ArchRule> factory) {

    public ArchRule create(String moduleBasePackage, HexagonalArchitectureSettings settings) {
        return factory.apply(moduleBasePackage, settings);
    }
}
