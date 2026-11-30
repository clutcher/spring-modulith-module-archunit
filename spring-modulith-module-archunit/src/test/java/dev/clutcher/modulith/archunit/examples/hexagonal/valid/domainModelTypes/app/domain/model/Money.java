package dev.clutcher.modulith.archunit.examples.hexagonal.valid.domainModelTypes.app.domain.model;

import java.math.BigDecimal;

public record Money(BigDecimal amount, String currency) {
}
