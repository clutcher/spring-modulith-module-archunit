package dev.clutcher.modulith.archunit.examples.hexagonal.invalid.fieldWithoutGetterInDomainModel.app.domain.model;

public class Invoice {
    private final String number;
    private final String customerName;

    public Invoice(String number, String customerName) {
        this.number = number;
        this.customerName = customerName;
    }

    public String getNumber() {
        return number;
    }
}
