package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

public record RaspberryPiDTO(
        Long id,
        Long generatedId,
        Long cluster,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> sensorStations
) {}