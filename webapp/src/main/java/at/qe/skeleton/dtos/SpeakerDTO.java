package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Data Transfer Object (DTO) representing a Speaker.
 * <p>
 * Contains the unique identifier of the speaker,
 * the ID of the room where the speaker is located,
 * and the ID of the associated sensor station.
 *
 * @param id            The unique identifier of the speaker.
 * @param room          The ID of the room where the speaker is located.
 * @param sensorStation The ID of the associated sensor station.
 */
public record SpeakerDTO(
    Long id,
    @Schema(name = "room", description = "Id of the room where the speaker is located")
    Long room,
    Long sensorStation
) {}