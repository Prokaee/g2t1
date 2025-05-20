package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Data Transfer Object (DTO) representing a Sensor Station.
 * <p>
 * Contains the unique identifier of the sensor station, along with
 * the IDs of the associated room and managing Raspberry Pi device.
 *
 * @param id         The unique identifier of the Sensor Station.
 * @param room       The ID of the room where the Sensor Station is located.
 * @param raspberryPi The ID of the managing Raspberry Pi.
 */
public record SensorStationDTO(
        Long id,
        @Schema(description = "Id of the room of the SensorStation")
        Long room,
        @Schema(description = "Id of the managing RaspberryPi")
        Long raspberryPi,
        Long generatedId
) {}