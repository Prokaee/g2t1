package at.qe.skeleton.dtos;

import at.qe.skeleton.model.Cluster;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

/**
 * Data Transfer Object (DTO) representing a network.
 * <p>
 * This DTO contains the unique identifier, a set of user IDs belonging to the network,
 * and the network's name. It is typically used to transfer network data between
 * application layers or to expose network information in API responses.
 *
 * <p>Swagger/OpenAPI annotations are included to generate accurate API documentation.
 *
 * @param id    The unique identifier of the network.
 * @param users A set of user IDs who are members of the network.
 * @param name  The name assigned to the network.
 */
public record NetworkDTO (
        Long id,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> users,
        String name
) {}
