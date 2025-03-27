package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;
import java.util.Set;

public record ClusterDTO (
        Long id,
        LocalTime timedPlaybackStart,
        Long playlist1,
        Long playlist2,
        Long network,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> raspberryPis,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> rooms,
        String name,
        boolean ecoModeEnabled,
        boolean timedPlaybackEnabled
) {}