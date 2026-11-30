package dev.clutcher.modulith.archunit.examples.hexagonal.valid.domainModelTypes.app.api;

import dev.clutcher.modulith.archunit.examples.hexagonal.valid.domainModelTypes.app.domain.model.PriceQuote;

public interface ApiForPriceQuotation {

    PriceQuote quote(String productCode);
}
