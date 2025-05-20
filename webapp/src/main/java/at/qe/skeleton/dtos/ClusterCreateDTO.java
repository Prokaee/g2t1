package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;
import java.util.Set;

/**
 * Data Transfer Object (DTO) for creating a cluster.
 * <p>
 * This DTO includes references to playlists, network, Raspberry Pis, and rooms
 * that are part of the cluster configuration, along with a human-readable name.
 * It is typically used for creating new clusters via RESTful API endpoints.
 *
 * <p>Swagger/OpenAPI annotations are used for accurate schema generation in API documentation.
 *
 * @param playlist1     The ID of the first playlist associated with the cluster.
 * @param playlist2     The ID of the second playlist associated with the cluster.
 * @param network       The ID of the network to which the cluster is connected.
 * @param raspberryPis  A set of Raspberry Pi device IDs that are part of the cluster.
 * @param rooms         A set of room IDs where the cluster is deployed.
 * @param name          The name assigned to the cluster.
 */
public record ClusterCreateDTO (
        Long playlist1,
        Long playlist2,
        Long network,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> raspberryPis,
        @ArraySchema(schema = @Schema(implementation = Long.class))
        Set<Long> rooms,
        String name
) {}