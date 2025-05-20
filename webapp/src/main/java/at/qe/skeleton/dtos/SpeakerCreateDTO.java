package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

public record SpeakerCreateDTO(
        @Schema(name = "room", description = "Id of the room of the speaker")
        Long room,
        Long sensorStation
) {}
