package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

public record BuildingDTO(
        Long id,
        String name,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> rooms
) {
}
