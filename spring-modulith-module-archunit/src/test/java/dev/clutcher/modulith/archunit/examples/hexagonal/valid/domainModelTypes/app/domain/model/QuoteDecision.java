package dev.clutcher.modulith.archunit.examples.hexagonal.valid.domainModelTypes.app.domain.model;

public sealed interface QuoteDecision {

    record Accepted(Money price) implements QuoteDecision {
    }

    record Rejected(QuoteStatus status) implements QuoteDecision {
    }
}
