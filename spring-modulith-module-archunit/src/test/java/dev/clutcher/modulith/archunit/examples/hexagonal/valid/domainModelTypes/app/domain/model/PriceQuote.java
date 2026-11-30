package dev.clutcher.modulith.archunit.examples.hexagonal.valid.domainModelTypes.app.domain.model;

public class PriceQuote {
    private final String productCode;
    private final Money price;
    private final QuoteStatus status;
    private final boolean discounted;

    public PriceQuote(String productCode, Money price, QuoteStatus status, boolean discounted) {
        this.productCode = productCode;
        this.price = price;
        this.status = status;
        this.discounted = discounted;
    }

    public String getProductCode() {
        return productCode;
    }

    public Money getPrice() {
        return price;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public boolean isDiscounted() {
        return discounted;
    }

    public QuoteDecision decide() {
        if (status == QuoteStatus.REJECTED) {
            throw new QuoteRejectedException(productCode);
        }
        return new QuoteDecision.Accepted(price);
    }
}
