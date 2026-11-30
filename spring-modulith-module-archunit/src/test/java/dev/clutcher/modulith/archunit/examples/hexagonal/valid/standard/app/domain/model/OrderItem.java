package dev.clutcher.modulith.archunit.examples.hexagonal.valid.standard.app.domain.model;

public class OrderItem {
    private final Order order;
    private final String name;
    private final boolean gift;

    public OrderItem(Order order, String name, boolean gift) {
        this.order = order;
        this.name = name;
        this.gift = gift;
    }

    public Order getOrder() {
        return order;
    }

    public String getName() {
        return name;
    }

    public boolean isGift() {
        return gift;
    }
}
