package dev.clutcher.modulith.archunit.examples.hexagonal.invalid.mapperAnnotatedWithOtherThanGenerated.out.mapper;

import org.mapstruct.AnnotateWith;
import org.mapstruct.Mapper;

@Mapper
@AnnotateWith(Deprecated.class)
public interface OrderMapper {
}
