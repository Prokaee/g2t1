package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Set;

/**
 * Data Transfer Object (DTO) representing a room with various settings and associations.
 * <p>
 * Contains room details such as name, building and cluster association,
 * night mode settings, eco mode configuration, timed playback options,
 * and related device IDs like speakers and sensor stations.
 *
 * <p>Swagger/OpenAPI annotations provide schema documentation for collections.
 *
 * @param id                  The unique identifier of the room.
 * @param name                The name of the room.
 * @param nightModeEnabled    Whether night mode is enabled for the room.
 * @param startTime           The start time of the night mode.
 * @param endTime             The end time of the night mode.
 * @param building            The ID of the building the room belongs to.
 * @param cluster             The ID of the cluster the room belongs to.
 * @param speakers            A set of speaker IDs associated with the room.
 * @param sensorStations      A set of sensor station IDs associated with the room.
 * @param ecoModeEnabled      Whether eco mode is enabled for the room.
 * @param ecoModeCooldown     The cooldown duration for the eco mode.
 * @param timedPlaybackEnabled Whether timed playback is enabled.
 * @param timedPlaybackStart  The start time for timed playback.
 */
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