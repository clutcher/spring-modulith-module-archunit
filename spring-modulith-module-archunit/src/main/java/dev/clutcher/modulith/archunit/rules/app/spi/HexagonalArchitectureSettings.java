package dev.clutcher.modulith.archunit.rules.app.spi;

public interface HexagonalArchitectureSettings {
    String getDrivingPortPackageMatcher();

    String getDrivenPortPackageMatcher();

    String getDrivingAdapterPackageMatcher();

    String getSpringDrivingAdapterPackageMatcher();

    String getDrivenAdapterPackageMatcher();

    String getApplicationServicesPackageMatcher();

    String getApplicationConfigurationPackageMatcher();

    String getApplicationRoot();

    String getDomainPackageMatcher();

    String getDomainModelPackageMatcher();

    String[] getAdditionalDomainModelAllowedPackages();

    String[] getControllerAnnotations();

    String[] getGeneratedClassAnnotations();
}
