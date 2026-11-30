package dev.clutcher.modulith.archunit.examples.hexagonal.valid.standard.app.domain.model;

public class Order {
    private final String id;

    public Order(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
