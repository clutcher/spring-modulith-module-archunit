package dev.clutcher.modulith.archunit.rules.out.spring;

import dev.clutcher.modulith.archunit.rules.app.spi.HexagonalArchitectureSettings;

import java.util.List;

public class HexagonalPackageSettingsUsingSpringProperties implements HexagonalArchitectureSettings {

    private Port port = new Port();
    private Adapter adapter = new Adapter();
    private Application application = new Application();
    private List<String> generatedClassAnnotations = List.of();
    private List<String> controllerAnnotations = List.of(
            "org.springframework.web.bind.annotation.RestController",
            "org.springframework.stereotype.Controller"
    );
    private List<String> additionalDomainModelAllowedPackages = List.of();

    public static class Port {
        private String driving = ".api..";
        private String driven = ".spi..";

        public String getDriving() {
            return driving;
        }

        public void setDriving(String driving) {
            this.driving = driving;
        }

        public String getDriven() {
            return driven;
        }

        public void setDriven(String driven) {
            this.driven = driven;
        }
    }

    public static class Adapter {
        private String driving = ".in..";
        private String springDriving = ".in.spring..";
        private String driven = ".out..";

        public String getDriving() {
            return driving;
        }

        public void setDriving(String driving) {
            this.driving = driving;
        }

        public String getSpringDriving() {
            return springDriving;
        }

        public void setSpringDriving(String springDriving) {
            this.springDriving = springDriving;
        }

        public String getDriven() {
            return driven;
        }

        public void setDriven(String driven) {
            this.driven = driven;
        }
    }

    public static class Application {
        private String root = ".app";
        private String domain = ".domain..";
        private String domainModel = ".domain.model..";
        private String services = ".domain.services..";
        private String configuration = ".config..";

        public String getRoot() {
            return root;
        }

        public void setRoot(String root) {
            this.root = root;
        }

        public String getDomain() {
            return domain;
        }

        public void setDomain(String domain) {
            this.domain = domain;
        }

        public String getDomainModel() {
            return domainModel;
        }

        public void setDomainModel(String domainModel) {
            this.domainModel = domainModel;
        }

        public String getServices() {
            return services;
        }

        public void setServices(String services) {
            this.services = services;
        }

        public String getConfiguration() {
            return configuration;
        }

        public void setConfiguration(String configuration) {
            this.configuration = configuration;
        }
    }

    public Port getPort() {
        return port;
    }

    public Adapter getAdapter() {
        return adapter;
    }

    public Application getApplication() {
        return application;
    }

    public void setPort(Port port) {
        this.port = port;
    }

    public void setAdapter(Adapter adapter) {
        this.adapter = adapter;
    }

    public void setApplication(Application application) {
        this.application = application;
    }

    public void setGeneratedClassAnnotations(List<String> generatedClassAnnotations) {
        this.generatedClassAnnotations = generatedClassAnnotations;
    }

    public void setControllerAnnotations(List<String> controllerAnnotations) {
        this.controllerAnnotations = controllerAnnotations;
    }

    public void setAdditionalDomainModelAllowedPackages(List<String> additionalDomainModelAllowedPackages) {
        this.additionalDomainModelAllowedPackages = additionalDomainModelAllowedPackages;
    }

    @Override
    public String getDrivingPortPackageMatcher() {
        return application.root + port.driving;
    }

    @Override
    public String getDrivenPortPackageMatcher() {
        return application.root + port.driven;
    }

    @Override
    public String getDrivingAdapterPackageMatcher() {
        return adapter.driving;
    }

    @Override
    public String getSpringDrivingAdapterPackageMatcher() {
        return adapter.springDriving;
    }

    @Override
    public String getDrivenAdapterPackageMatcher() {
        return adapter.driven;
    }

    @Override
    public String getApplicationRoot() {
        return application.root;
    }

    @Override
    public String getDomainPackageMatcher() {
        return application.root + application.domain;
    }

    @Override
    public String getDomainModelPackageMatcher() {
        return application.root + application.domainModel;
    }

    @Override
    public String getApplicationServicesPackageMatcher() {
        return application.root + application.services;
    }

    @Override
    public String getApplicationConfigurationPackageMatcher() {
        return application.configuration;
    }

    @Override
    public String[] getAdditionalDomainModelAllowedPackages() {
        return additionalDomainModelAllowedPackages.toArray(String[]::new);
    }

    @Override
    public String[] getControllerAnnotations() {
        return controllerAnnotations.toArray(String[]::new);
    }

    @Override
    public String[] getGeneratedClassAnnotations() {
        return generatedClassAnnotations.toArray(String[]::new);
    }
}
