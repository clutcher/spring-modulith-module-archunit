package dev.clutcher.modulith.archunit.rules.out.spring;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import java.util.Map;

class HexagonalPackageSettingsUsingSpringPropertiesTest {

    private static final String PREFIX = "dev.clutcher.modulith.archunit.rules.hexagonal.package";

    @Test
    void shouldUseHexagonalDefaultsWhenNoPropertiesAreSet() {
        // given
        Map<String, String> properties = Map.of();

        // when
        HexagonalPackageSettingsUsingSpringProperties settings = bindSettings(properties);

        // then
        Assertions.assertEquals(".app.domain..", settings.getDomainPackageMatcher());
        Assertions.assertEquals(".app.domain.model..", settings.getDomainModelPackageMatcher());
        Assertions.assertEquals(".in.spring..", settings.getSpringDrivingAdapterPackageMatcher());
        Assertions.assertArrayEquals(new String[]{
                "org.springframework.web.bind.annotation.RestController",
                "org.springframework.stereotype.Controller"
        }, settings.getControllerAnnotations());
        Assertions.assertArrayEquals(new String[0], settings.getAdditionalDomainModelAllowedPackages());
        Assertions.assertArrayEquals(new String[0], settings.getGeneratedClassAnnotations());
    }

    @Test
    void shouldUseConfiguredPackagesAndAnnotationsWhenPropertiesAreSet() {
        // given
        Map<String, String> properties = Map.of(
                PREFIX + ".application.root", ".core",
                PREFIX + ".application.domain-model", ".domain.entities..",
                PREFIX + ".adapter.spring-driving", ".in.events..",
                PREFIX + ".controller-annotations[0]", "com.netflix.graphql.dgs.DgsComponent",
                PREFIX + ".additional-domain-model-allowed-packages[0]", "org.springframework.modulith..",
                PREFIX + ".generated-class-annotations[0]", "jakarta.annotation.Generated"
        );

        // when
        HexagonalPackageSettingsUsingSpringProperties settings = bindSettings(properties);

        // then
        Assertions.assertEquals(".core.domain.entities..", settings.getDomainModelPackageMatcher());
        Assertions.assertEquals(".in.events..", settings.getSpringDrivingAdapterPackageMatcher());
        Assertions.assertArrayEquals(new String[]{"com.netflix.graphql.dgs.DgsComponent"},
                settings.getControllerAnnotations());
        Assertions.assertArrayEquals(new String[]{"org.springframework.modulith.."},
                settings.getAdditionalDomainModelAllowedPackages());
        Assertions.assertArrayEquals(new String[]{"jakarta.annotation.Generated"},
                settings.getGeneratedClassAnnotations());
    }

    private static HexagonalPackageSettingsUsingSpringProperties bindSettings(Map<String, String> properties) {
        Binder binder = new Binder(new MapConfigurationPropertySource(properties));
        return binder.bindOrCreate(PREFIX, Bindable.of(HexagonalPackageSettingsUsingSpringProperties.class));
    }
}
