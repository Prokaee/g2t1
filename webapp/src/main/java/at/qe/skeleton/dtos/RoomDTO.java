package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Set;

public record RoomDTO(
        Long id,
        String name,
        Boolean nightModeEnabled,
        LocalTime startTime,
        LocalTime endTime,
        Long building,
        Long cluster,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> speakers,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> sensorStations,
        Set<Long> sensorStationGeneratedId,
        boolean ecoModeEnabled,
        Duration ecoModeCooldown,
        boolean timedPlaybackEnabled,
        LocalTime timedPlaybackStart
) {}