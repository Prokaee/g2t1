package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;


/**
 * Data Transfer Object (DTO) representing a building.
 * <p>
 * This DTO includes the building's ID, name, and the set of room IDs associated with it.
 * It is used for transferring building data between different layers of the application,
 * especially in RESTful API contexts.
 *
 * <p>Swagger/OpenAPI annotations are used for API schema generation.
 *
 * @param id    The unique identifier of the building.
 * @param name  The name of the building.
 * @param rooms A set of room IDs that belong to this building.
 */
public record BuildingDTO(
        Long id,
        String name,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> rooms
) {}