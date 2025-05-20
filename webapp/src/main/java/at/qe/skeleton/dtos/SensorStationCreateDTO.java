package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Data Transfer Object (DTO) for creating a new Sensor Station.
 * <p>
 * Contains the IDs of the room where the sensor station is located
 * and the managing Raspberry Pi device.
 *
 * @param room       The ID of the room of the Sensor Station.
 * @param raspberryPi The ID of the managing Raspberry Pi.
 */
public record SensorStationCreateDTO(
        @Schema(description = "Id of the room of the SensorStation")
        Long room,
        @Schema(description = "Id of the managing RaspberryPi")
        Long raspberryPi
) {}