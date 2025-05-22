package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

/**
 * Data Transfer Object (DTO) representing a Raspberry Pi device.
 * <p>
 * This DTO contains identifiers for the Raspberry Pi itself, the generated device ID,
 * the cluster it belongs to, and a set of associated sensor station IDs.
 *
 * <p>Swagger/OpenAPI annotations provide detailed schema documentation.
 *
 * @param id             The unique identifier of the Raspberry Pi.
 * @param generatedId    The generated device identifier.
 * @param cluster        The ID of the cluster this Raspberry Pi belongs to.
 * @param sensorStations A set of sensor station IDs associated with this Raspberry Pi.
 */
public record RaspberryPiDTO(
        Long id,
        Long generatedId,
        Long cluster,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> sensorStations
) {}