package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

/**
 * Data Transfer Object (DTO) for creating a network.
 * <p>
 * This DTO contains the set of user IDs that belong to the network
 * and the name of the network to be created.
 * It is typically used when submitting new network data via API requests.
 *
 * <p>Swagger/OpenAPI annotations are included for API schema documentation.
 *
 * @param users A set of user IDs who are members of the network.
 * @param name  The name assigned to the network.
 */
public record NetworkCreateDTO (
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> users,
        String name
) {}
