package at.qe.skeleton.dtos;

import at.qe.skeleton.model.Cluster;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

public record NetworkDTO (
        Long id,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> clusters,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> users,
        String name
) {}
