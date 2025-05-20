package at.qe.skeleton.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Data Transfer Object (DTO) for creating a new Raspberry Pi entry.
 * <p>
 * This DTO contains the identifier of the cluster to which the Raspberry Pi will be assigned.
 * It is typically used to submit new Raspberry Pi data via API requests.
 *
 * @param cluster The ID of the assigned cluster.
 */
public record RaspberryPiCreateDTO(
        @Schema(description = "Id of the assigned cluster")
        Long cluster
) {}