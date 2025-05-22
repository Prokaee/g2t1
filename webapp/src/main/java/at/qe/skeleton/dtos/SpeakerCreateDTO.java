package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;


/**
 * Data Transfer Object (DTO) for creating a new Speaker.
 * <p>
 * Contains the ID of the room where the speaker is located
 * and the ID of the associated sensor station.
 *
 * @param room          The ID of the room of the speaker.
 * @param sensorStation The ID of the associated sensor station.
 */
public record SpeakerCreateDTO(
        @Schema(name = "room", description = "Id of the room of the speaker")
        Long room,
        Long sensorStation
) {}
