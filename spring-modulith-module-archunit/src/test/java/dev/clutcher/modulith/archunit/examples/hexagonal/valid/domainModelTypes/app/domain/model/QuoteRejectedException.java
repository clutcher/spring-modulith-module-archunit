package dev.clutcher.modulith.archunit.examples.hexagonal.valid.domainModelTypes.app.domain.model;

public class QuoteRejectedException extends RuntimeException {

    public QuoteRejectedException(String productCode) {
        super("Quote rejected for product " + productCode);
    }
}
