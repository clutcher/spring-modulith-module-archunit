package dev.clutcher.modulith.archunit.examples.hexagonal.invalid.domainModelExposedInGraphqlController.in.graphql;

import dev.clutcher.modulith.archunit.examples.hexagonal.invalid.domainModelExposedInGraphqlController.app.domain.model.Product;
import org.springframework.stereotype.Controller;

@Controller
public class ProductGraphqlController {

    public Product product(String code) {
        return new Product(code, "Circuit breaker S201");
    }
}
