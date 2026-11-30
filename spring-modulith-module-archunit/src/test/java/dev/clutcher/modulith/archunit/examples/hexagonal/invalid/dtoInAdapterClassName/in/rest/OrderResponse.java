package dev.clutcher.modulith.archunit.examples.hexagonal.invalid.dtoInAdapterClassName.in.rest;

import java.util.List;

public record OrderResponse(String id, List<EntryDto> entries) {

    public record EntryDto(String productCode, int quantity) {
    }
}
