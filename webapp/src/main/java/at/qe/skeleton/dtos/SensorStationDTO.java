package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

public record SensorStationDTO(
        Long id,
        @Schema(description = "Id of the room of the SensorStation")
        Long room,
        @Schema(description = "Id of the managing RaspberryPi")
        Long raspberryPi,
        Long generatedId
) {}