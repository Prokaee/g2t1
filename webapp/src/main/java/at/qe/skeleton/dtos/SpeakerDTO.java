package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

public record SpeakerDTO(
    Long id,
    @Schema(name = "room", description = "Id of the room where the speaker is located")
    Long room,
    Long sensorStation
) {}