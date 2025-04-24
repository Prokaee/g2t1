package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

public record NetworkCreateDTO (
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> clusters,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> users,
        String name
) {}
